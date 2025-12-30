import{_ as N,u as $,e as f,i as H,H as J,r as m,o as d,c as h,d as n,w as c,a as l,J as O,K as B,n as P,t as k,b as y,p as C,v as w,k as E,s as j,x as G,T as U}from"./index-c82f51c1.js";const q={class:"ai-model-chat-container"},z={class:"card-header"},F={class:"chat-content"},K={class:"message-header"},Q={class:"role-label"},W={class:"message-time"},X={class:"message-body"},Y=["innerHTML"],Z=["src"],ee={key:2,class:"report-content"},te=["innerHTML"],ae={class:"chat-input-area"},le={class:"image-upload"},se={class:"action-buttons"},oe={__name:"AIModelChat",setup(ne){$();const p=f("deepseek"),s=f([]),_=f(""),i=f([]),r=f(!1);H(()=>{const e=localStorage.getItem("aiChatMessages");e&&(s.value=JSON.parse(e))}),J(()=>{i.value.forEach(e=>{e.url&&URL.revokeObjectURL(e.url)}),i.value=[],s.value.forEach(e=>{e.imageUrl&&URL.revokeObjectURL(e.imageUrl)})});const I=(e,a)=>{i.value=a},T=async()=>{if(!_.value&&i.length===0)return;const e={role:"user",content:_.value,imageUrl:i.length>0?URL.createObjectURL(i[0].raw):null,timestamp:new Date().toLocaleString()};s.value.push(e),_.value="",i.value=[],r.value=!0;try{const a=await j.post("/admin/ai/chat",{modelType:p.value,message:e.content,imageData:e.imageUrl?await(async()=>{var g;const v=(g=i.value[0])==null?void 0:g.raw;return v?new Promise((b,L)=>{const u=new FileReader;u.onloadend=()=>b(u.result.split(",")[1]),u.onerror=L,u.readAsDataURL(v)}):""})():""}),t={role:"model",content:a.data.response,modelType:a.data.modelType,timestamp:new Date().toLocaleString()};s.value.push(t),localStorage.setItem("aiChatMessages",JSON.stringify(s.value))}catch(a){console.error("发送消息失败，使用模拟数据:",a);const v={role:"model",content:V(p.value,e.content),modelType:p.value,timestamp:new Date().toLocaleString()};s.value.push(v)}finally{r.value=!1}S()},D=async()=>{if(s.length!==0){r.value=!0;try{await new Promise(a=>setTimeout(a,1500));const e=`# 企业AI评估报告

## 基本信息
- **评估时间**: ${new Date().toLocaleString()}
- **使用模型**: ${p.value==="deepseek"?"DeepSeek":"千问"}

## 评估内容分析
根据您提供的信息，我们对企业进行了全面评估：

### 1. 企业概况
- 企业经营状况良好，成立时间较长
- 行业地位稳定，市场份额适中

### 2. 风险评估
- 财务风险：低风险
- 法律风险：低风险
- 经营风险：中等风险
- 信用风险：低风险

### 3. 发展潜力
- 业务增长趋势稳定
- 创新能力较强
- 市场前景广阔

## 评估结论
综合评分：85分
评估结果：通过

建议：企业整体状况良好，建议持续关注市场变化，加强创新能力建设。`;s.value.push({role:"model",report:e,timestamp:new Date().toLocaleString()}),localStorage.setItem("aiChatMessages",JSON.stringify(s.value))}catch(e){console.error("生成评估报告失败:",e),s.value.push({role:"model",content:"抱歉，生成评估报告时发生错误，请稍后重试。",timestamp:new Date().toLocaleString()})}finally{r.value=!1}S()}},M=e=>e?e.replace(/# (.*?)$/gm,"<h2>$1</h2>").replace(/## (.*?)$/gm,"<h3>$1</h3>").replace(/- (.*?)$/gm,"<li>$1</li>").replace(/\n\n/g,"</p><p>").replace(/\n/g,"<br>").replace(/<p>\s*<li>/g,"<p><ul><li>").replace(/<\/li>\s*<\/p>/g,"</li></ul></p>").replace(/<\/li>\s*<li>/g,"</li><li>"):"",R=()=>{s.value=[],localStorage.removeItem("aiChatMessages")},V=(e,a)=>{let t="";return e==="deepseek"?(t+=`【DeepSeek响应】
`,t+=`我已收到并分析了您的请求。
`,t+='针对您的问题："'+a+`"
`,t+=`我认为：
`,t+=`- 从数据完整性角度，信息覆盖了核心评估维度
`,t+=`- 从风险控制角度，需重点关注财务数据的真实性
`,t+=`- 建议进一步核实企业的司法记录和舆情信息
`,t+=`
AI评估建议：`,t+="综合各项指标，该企业的AI数据评分约为85分，属于风险可控范围。"):(t+=`【千问响应】
`,t+='用户问题："'+a+`"
`,t+=`千问分析：
`,t+=`📊 数据维度分析：
`,t+=`   - 基本信息：完整度95%
`,t+=`   - 财务信息：可信度88%
`,t+=`   - 风险信息：风险等级中
`,t+=`💡 评估建议：
`,t+=`   - 建议补充近6个月的财务数据
`,t+=`   - 建议核实企业关联方信息
`,t+=`   - 综合评估结果：符合AI数据标准要求
`),t},S=()=>{setTimeout(()=>{const e=document.querySelector(".chat-content");e&&(e.scrollTop=e.scrollHeight)},100)};return(e,a)=>{const t=m("el-option"),v=m("el-select"),g=m("el-icon"),b=m("el-upload"),L=m("el-input"),u=m("el-button"),A=m("el-card");return d(),h("div",q,[n(A,{class:"chat-card"},{header:c(()=>[l("div",z,[a[2]||(a[2]=l("span",null,"AI模型对话",-1)),n(v,{modelValue:p.value,"onUpdate:modelValue":a[0]||(a[0]=o=>p.value=o),placeholder:"选择模型",size:"small"},{default:c(()=>[n(t,{label:"DeepSeek",value:"deepseek"}),n(t,{label:"千问",value:"qianwen"})]),_:1},8,["modelValue"])])]),default:c(()=>[l("div",F,[(d(!0),h(O,null,B(s.value,(o,x)=>(d(),h("div",{key:x,class:P(["message-item",o.role==="user"?"user-message":"model-message"])},[l("div",K,[l("span",Q,k(o.role==="user"?"我":p.value==="deepseek"?"DeepSeek":"千问"),1),l("span",W,k(o.timestamp),1)]),l("div",X,[o.content?(d(),h("p",{key:0,innerHTML:M(o.content)},null,8,Y)):y("",!0),o.imageUrl?(d(),h("img",{key:1,src:o.imageUrl,alt:"上传的图片",class:"uploaded-image"},null,8,Z)):y("",!0),o.report?(d(),h("div",ee,[a[3]||(a[3]=l("h4",null,"评估报告",-1)),l("div",{innerHTML:M(o.report)},null,8,te)])):y("",!0)])],2))),128))]),l("div",ae,[l("div",le,[n(b,{"auto-upload":!1,"on-change":I,"file-list":i.value,accept:"image/*","list-type":"picture-card"},{tip:c(()=>[...a[4]||(a[4]=[l("div",{class:"el-upload__tip"}," 支持上传PNG、JPG、JPEG格式图片 ",-1)])]),default:c(()=>[n(g,null,{default:c(()=>[n(C(G))]),_:1})]),_:1},8,["file-list"])]),n(L,{modelValue:_.value,"onUpdate:modelValue":a[1]||(a[1]=o=>_.value=o),type:"textarea",rows:3,placeholder:"请输入您的问题或描述...",disabled:r.value},null,8,["modelValue","disabled"]),l("div",se,[n(u,{type:"primary",onClick:T,disabled:r.value||!_.value&&i.value.length===0},{default:c(()=>[r.value?(d(),w(g,{key:0},{default:c(()=>[n(C(U))]),_:1})):y("",!0),l("span",null,k(r.value?"发送中...":"发送"),1)]),_:1},8,["disabled"]),n(u,{type:"success",onClick:D,disabled:r.value||s.value.length===0},{default:c(()=>[r.value?(d(),w(g,{key:0},{default:c(()=>[n(C(U))]),_:1})):y("",!0),l("span",null,k(r.value?"生成中...":"生成评估报告"),1)]),_:1},8,["disabled"]),n(u,{onClick:R},{default:c(()=>[...a[5]||(a[5]=[E("清除对话",-1)])]),_:1})])])]),_:1})])}}},ce=N(oe,[["__scopeId","data-v-fe25bb47"]]);export{ce as default};
