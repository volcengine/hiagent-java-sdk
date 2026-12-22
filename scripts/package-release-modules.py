"""Package SDK module JARs with standalone consumer POMs in Maven layout."""

import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile

NS = "http://maven.apache.org/POM/4.0.0"
ET.register_namespace("", NS)


def tag(name):
    return f"{{{NS}}}{name}"


def coordinate(node):
    return node.findtext(tag("groupId")), node.findtext(tag("artifactId"))


def package(root, modules):
    parent = ET.parse(root / "pom.xml").getroot()
    properties = {item.tag.split("}")[-1]: item.text for item in parent.find(tag("properties"))}
    version = properties["revision"]
    properties["project.version"] = version
    managed = {
        coordinate(item): item.findtext(tag("version"))
        for item in parent.find(f"{tag('dependencyManagement')}/{tag('dependencies')}")
    }
    entries = []
    for name in modules:
        module = ET.parse(root / name / "pom.xml").getroot()
        if module.findtext(tag("artifactId")) != name or module.find(tag("version")) is not None:
            raise ValueError(f"{name} does not inherit the common SDK version")
        group = module.find(tag("parent")).findtext(tag("groupId"))
        pom = ET.Element(tag("project"))
        for key, value in (("modelVersion", "4.0.0"), ("groupId", group), ("artifactId", name),
                           ("version", version), ("packaging", "jar")):
            ET.SubElement(pom, tag(key)).text = value
        dependencies = ET.SubElement(pom, tag("dependencies"))
        for dep in module.find(tag("dependencies")):
            if dep.findtext(tag("scope")) == "test":
                continue
            dep_version = dep.find(tag("version"))
            if dep_version is None:
                dep_version = ET.Element(tag("version"))
                dep_version.text = managed[coordinate(dep)]
                dep.insert(2, dep_version)
            dep_version.text = re.sub(r"\$\{([^}]+)\}", lambda m: properties[m[1]], dep_version.text)
            dependencies.append(dep)
        ET.indent(pom, space="  ")
        pom_xml = ET.tostring(pom, encoding="utf-8", xml_declaration=True)
        if b"${" in pom_xml:
            raise ValueError(f"Unresolved POM property for {name}")
        stem = f"{name}-{version}"
        path = f"{group.replace('.', '/')}/{name}/{version}/{stem}"
        jar = root / name / "target" / f"{stem}.jar"
        with ZipFile(jar) as built:
            meta = built.read(f"META-INF/maven/{group}/{name}/pom.properties")
            if f"version={version}".encode() not in meta.splitlines():
                raise ValueError(f"Unexpected Maven version in {jar}")
        entries.append((path, pom_xml, jar))

    destination = root / "target" / f"hiagent-java-sdk-{version}-modules-maven.zip"
    destination.parent.mkdir(exist_ok=True)
    with ZipFile(destination, "w", ZIP_DEFLATED) as output:
        for path, pom, jar in entries:
            output.writestr(path + ".pom", pom)
            output.write(jar, path + ".jar")
    print(destination)


if __name__ == "__main__":
    package(Path(__file__).resolve().parents[1], sys.argv[1].split(","))
