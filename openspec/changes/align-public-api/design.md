应用接口沿用 `ChatClient` 的 app key 路径；知识库和工具复用 TOP 客户端。新增响应字段使用可选类型，旧回包无需提供。multipart 的字节及 boundary 必须与签名输入一致；旧 `UploadBlob` 保持旧路径。Agent 版本开关和渠道绑定字段区分缺省与显式值。
