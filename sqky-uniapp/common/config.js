// const ROOTPATH = "https://ysx.xianmxkj.com/sqx_fast";
// const ROOTPATH1 = "https://ysx.xianmxkj.com/sqx_fast";
// const ROOTPATH2 = "wss://ysx.xianmxkj.com/wss/websocket/69";//联系客服
// const ROOTPATH3 = "wss://ysx.xianmxkj.com/wss/chatSocket/";//聊天

// 开发环境 API 基址（与 manifest.json h5.devServer.proxy → localhost:9140 一致）
// const ROOTPATH = "http://localhost:9140/sqx_fast";
// const ROOTPATH3 = "ws://localhost:9140/sqx_fast/"; //聊天
const ROOTPATH = "https://sqky.xianmxkj.com/sqx_fast";
const ROOTPATH3 = "wss://sqky.xianmxkj.com/sqx_fast/"; //聊天
const config = {
	APIHOST: ROOTPATH,
	WSHOST1: ROOTPATH3,
	/** 用户端 H5 公开地址（小程序/App 生成邀请链接与二维码；留空则用后端 sys_h5_domain） */
	H5_PUBLIC_URL: "",
};
export default config;
