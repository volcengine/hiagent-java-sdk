# Copyright (c) 2024 Bytedance Ltd. and/or its affiliates
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

# Makefile for hiagent-java-sdk (Maven multi-module)

# Maven options
MVN = mvn
MVN_OPTS = -B

# Modules
MODULES = hiagent-api hiagent-components hiagent-eva hiagent-observe
RELEASE_MODULES = hiagent-api,hiagent-chat,hiagent-components,hiagent-eva,hiagent-observe,hiagent-tool

.PHONY: all build clean test install package release-modules deploy run help

## 默认任务：构建全部模块
all: build

## 构建所有模块
build:
	$(MVN) $(MVN_OPTS) clean install

## 清理构建产物
clean:
	$(MVN) $(MVN_OPTS) clean

## 运行全部测试
test:
	$(MVN) $(MVN_OPTS) test

## 只构建某个模块
# 用法: make module MODULE=api
module:
ifneq ($(MODULE),)
	$(MVN) $(MVN_OPTS) -pl $(MODULE) -am clean install
else
	@echo "用法: make module MODULE=<模块名>"
	@echo "可选模块: $(MODULES)"
	@exit 1
endif

## 打包全部模块
package:
	$(MVN) $(MVN_OPTS) package

## 打包六个 SDK 模块供手动上传，不包含 Hibot 或已发布的主包
release-modules:
	$(MVN) $(MVN_OPTS) -pl $(RELEASE_MODULES) -am clean verify
	python3 scripts/package-release-modules.py $(RELEASE_MODULES)

## 安装到本地仓库
install:
	$(MVN) $(MVN_OPTS) install

## 发布到远程仓库（需要配置 settings.xml）
deploy:
	$(MVN) $(MVN_OPTS) deploy

## 运行示例
# 用法: make run CLASS=com.volcengine.hiagent.examples.ExampleMain
run:
ifneq ($(CLASS),)
	$(MVN) $(MVN_OPTS) -pl examples exec:java -Dexec.mainClass=$(CLASS)
else
	@echo "用法: make run CLASS=com.volcengine.hiagent.examples.ExampleMain"
	@exit 1
endif

## 显示帮助
help:
	@echo "HiAgent Java SDK Makefile 可用命令:"
	@echo "  make build       - 构建所有模块"
	@echo "  make clean       - 清理构建产物"
	@echo "  make test        - 运行全部测试"
	@echo "  make module MODULE=<模块名>  - 构建单个模块 ($(MODULES))"
	@echo "  make package     - 打包所有模块"
	@echo "  make release-modules - 生成独立 SDK 模块的 Maven 上传包"
	@echo "  make install     - 安装到本地 Maven 仓库"
	@echo "  make deploy      - 发布到远程 Maven 仓库"
	@echo "  make run CLASS=<MainClass>  - 运行指定类"
