import{_ as X,z as Y,r as m,h as Z,a as d,o as c,c as A,e as V,w as l,k as ee,b as s,f as t,g as u,t as r,F as j,d as B,i as g,E as I,l as L,v as O,C as F,D as te}from"./index.392159f0.js";import{r as U}from"./index.fa23c9a1.js";import"./index.d59a507a.js";const oe={class:"resource-detail"},se={class:"resource-header"},le={class:"resource-info"},ae={class:"info-item"},ne={class:"value"},re={class:"info-item"},ue={class:"value"},ce={class:"info-item"},ie={class:"value"},de={class:"info-item"},pe={class:"value"},me={class:"info-item"},ve={class:"value"},_e={class:"info-item"},fe={class:"value"},ge={class:"resource-description"},ye={class:"resource-content"},Ve={key:0,class:"content-body"},we={class:"resource-actions"},be={class:"preview-container"},ke=["src"],Ae={class:"resource-comments"},Ie={class:"comment-header"},Pe={class:"comment-user"},he={class:"comment-time"},Ce={class:"comment-content"},De={class:"comment-score"},Ue={class:"dialog-footer"},Re={__name:"ResourceDetail",setup(xe){const M=Y(),v=m(M.params.id),a=m(null),C=m([]),P=m(!1),w=m(!1),h=m(!1),b=m(""),D=m(null),k=m({score:5,content:""}),E={score:[{required:!0,message:"\u8BF7\u9009\u62E9\u8BC4\u5206",trigger:"change"}],content:[{required:!0,message:"\u8BF7\u8F93\u5165\u8BC4\u4EF7\u5185\u5BB9",trigger:"blur"}]},R=o=>new Date(o).toLocaleString(),z=o=>o<1024?o+" B":o<1024*1024?(o/1024).toFixed(2)+" KB":(o/(1024*1024)).toFixed(2)+" MB",q=async()=>{try{console.log("\u8C03\u7528 API \u4E0B\u8F7D\u8D44\u6E90\uFF0C\u8D44\u6E90ID:",v.value);const o=await U.download(v.value);console.log("\u4E0B\u8F7D API \u54CD\u5E94:",o);const e=o.data||o;if(((o.headers||{})["content-type"]||"").includes("text/html")){I.warning("\u6587\u4EF6\u4E0D\u5B58\u5728\uFF0C\u5F53\u524D\u4F7F\u7528\u7684\u662F\u793A\u4F8B\u6570\u636E");return}const f=new Blob([e],{type:"application/octet-stream"}),p=URL.createObjectURL(f),y=document.createElement("a");y.href=p,y.download=a.value.fileName||"download",y.click(),URL.revokeObjectURL(p),I.success("\u4E0B\u8F7D\u6210\u529F")}catch(o){console.error("\u4E0B\u8F7D\u5931\u8D25",o),console.error("\u9519\u8BEF\u8BE6\u60C5:",o.message,o.stack),I.error("\u4E0B\u8F7D\u5931\u8D25")}},$=async()=>{var o;try{h.value=!0,b.value="",console.log("\u8C03\u7528 API \u9884\u89C8\u8D44\u6E90\uFF0C\u8D44\u6E90ID:",v.value);const e=await U.preview(v.value);console.log("\u9884\u89C8 API \u54CD\u5E94:",e);let _;e.data?_=e.data:_=e;const i=new Blob([_],{type:((o=e.headers)==null?void 0:o["content-type"])||"text/html"}),f=URL.createObjectURL(i);b.value=f,console.log("\u9884\u89C8 URL:",b.value)}catch(e){console.error("\u9884\u89C8\u5931\u8D25",e),console.error("\u9519\u8BEF\u8BE6\u60C5:",e.message,e.stack),I.error("\u9884\u89C8\u5931\u8D25"),h.value=!1}},G=async()=>{try{P.value=!P.value}catch(o){console.error("\u64CD\u4F5C\u5931\u8D25",o)}},H=async()=>{if(!!D.value)try{await D.value.validate(),w.value=!1,I.success("\u8BC4\u4EF7\u6210\u529F")}catch(o){console.error("\u8BC4\u4EF7\u5931\u8D25",o)}},J=async()=>{try{console.log("\u8C03\u7528 API \u52A0\u8F7D\u8D44\u6E90\u8BE6\u60C5\uFF0C\u8D44\u6E90ID:",v.value);const o=await U.getDetail(v.value);console.log("\u8D44\u6E90\u8BE6\u60C5 API \u54CD\u5E94:",o),o&&o.code===200&&o.data?(a.value=o.data,console.log("\u8D44\u6E90\u8BE6\u60C5\u6570\u636E:",a.value)):(console.log("API \u8FD4\u56DE\u6570\u636E\u4E3A\u7A7A\uFF0C\u4F7F\u7528\u6A21\u62DF\u6570\u636E"),x())}catch(o){console.error("\u52A0\u8F7D\u8D44\u6E90\u8BE6\u60C5\u5931\u8D25",o),console.error("\u9519\u8BEF\u8BE6\u60C5:",o.message,o.stack),x()}console.log("\u6700\u7EC8resource\u503C:",a.value)},x=()=>{a.value={id:v.value,title:"Vue 3 \u5B9E\u6218\u6559\u7A0B",description:"\u4ECE\u96F6\u5F00\u59CB\u5B66\u4E60 Vue 3\uFF0C\u638C\u63E1\u7EC4\u5408\u5F0F API \u548C\u6700\u65B0\u7279\u6027\u3002\u672C\u6559\u7A0B\u6DB5\u76D6\u4E86 Vue 3 \u7684\u6838\u5FC3\u6982\u5FF5\uFF0C\u5305\u62EC Composition API\u3001\u54CD\u5E94\u5F0F\u7CFB\u7EDF\u3001\u7EC4\u4EF6\u901A\u4FE1\u7B49\u5185\u5BB9\u3002\u901A\u8FC7\u5927\u91CF\u7684\u5B9E\u4F8B\u548C\u7EC3\u4E60\uFF0C\u5E2E\u52A9\u4F60\u5FEB\u901F\u638C\u63E1 Vue 3 \u7684\u5F00\u53D1\u6280\u5DE7\u3002",content:`# Vue 3 \u5B9E\u6218\u6559\u7A0B

## \u7B2C\u4E00\u7AE0\uFF1AVue 3 \u7B80\u4ECB

Vue 3 \u662F Vue.js \u6846\u67B6\u7684\u6700\u65B0\u7248\u672C\uFF0C\u4E8E 2020 \u5E74 9 \u6708\u53D1\u5E03\u3002\u5B83\u5E26\u6765\u4E86\u8BB8\u591A\u65B0\u7279\u6027\u548C\u6539\u8FDB\uFF0C\u5305\u62EC\uFF1A

- Composition API\uFF1A\u63D0\u4F9B\u4E86\u4E00\u79CD\u65B0\u7684\u4EE3\u7801\u7EC4\u7EC7\u65B9\u5F0F\uFF0C\u4F7F\u4EE3\u7801\u66F4\u6613\u4E8E\u7EF4\u62A4\u548C\u590D\u7528
- \u54CD\u5E94\u5F0F\u7CFB\u7EDF\u6539\u8FDB\uFF1A\u4F7F\u7528 Proxy \u4EE3\u66FF Object.defineProperty\uFF0C\u63D0\u4F9B\u66F4\u5168\u9762\u7684\u54CD\u5E94\u5F0F\u652F\u6301
- \u6027\u80FD\u4F18\u5316\uFF1A\u5305\u62EC\u7F16\u8BD1\u4F18\u5316\u3001\u6E32\u67D3\u4F18\u5316\u7B49
- \u66F4\u597D\u7684 TypeScript \u652F\u6301

## \u7B2C\u4E8C\u7AE0\uFF1AVue 3 \u57FA\u7840

### 2.1 \u521B\u5EFA Vue \u5E94\u7528

\u5728 Vue 3 \u4E2D\uFF0C\u6211\u4EEC\u4F7F\u7528 createApp \u51FD\u6570\u6765\u521B\u5EFA Vue \u5E94\u7528\uFF1A

\`\`javascript
import { createApp } from 'vue'
import App from './App.vue'

createApp(App).mount('#app')
\`\`

### 2.2 \u7EC4\u4EF6

Vue 3 \u4E2D\u7684\u7EC4\u4EF6\u5B9A\u4E49\u4E0E Vue 2 \u7C7B\u4F3C\uFF0C\u4F46\u53EF\u4EE5\u4F7F\u7528 Composition API\uFF1A

\`\`javascript
// template \u90E8\u5206
&lt;template&gt;
  &lt;div&gt;{{ message }}&lt;/div&gt;
&lt;/template&gt;

// script setup \u90E8\u5206
&lt;script setup&gt;
import { ref } from 'vue'

const message = ref('Hello Vue 3!')
&lt;/script&gt;
\`\`

## \u7B2C\u4E09\u7AE0\uFF1AComposition API

### 3.1 \u57FA\u672C\u6982\u5FF5

Composition API \u662F Vue 3 \u4E2D\u65B0\u589E\u7684 API\uFF0C\u5B83\u5141\u8BB8\u6211\u4EEC\u6309\u529F\u80FD\u7EC4\u7EC7\u4EE3\u7801\uFF0C\u800C\u4E0D\u662F\u6309\u9009\u9879\u7C7B\u578B\u3002

### 3.2 \u54CD\u5E94\u5F0F API

- ref\uFF1A\u521B\u5EFA\u54CD\u5E94\u5F0F\u53D8\u91CF
- reactive\uFF1A\u521B\u5EFA\u54CD\u5E94\u5F0F\u5BF9\u8C61
- computed\uFF1A\u521B\u5EFA\u8BA1\u7B97\u5C5E\u6027
- watch\uFF1A\u76D1\u542C\u54CD\u5E94\u5F0F\u6570\u636E\u53D8\u5316

### 3.3 \u751F\u547D\u5468\u671F\u94A9\u5B50

Vue 3 \u4E2D\u7684\u751F\u547D\u5468\u671F\u94A9\u5B50\u4E0E Vue 2 \u7C7B\u4F3C\uFF0C\u4F46\u9700\u8981\u4ECE vue \u4E2D\u5BFC\u5165\uFF1A

\`\`javascript
import { onMounted, onUpdated, onUnmounted } from 'vue'

onMounted(() => {
  console.log('\u7EC4\u4EF6\u5DF2\u6302\u8F7D')
})

onUpdated(() => {
  console.log('\u7EC4\u4EF6\u5DF2\u66F4\u65B0')
})

onUnmounted(() => {
  console.log('\u7EC4\u4EF6\u5DF2\u5378\u8F7D')
})
\`\`

## \u7B2C\u56DB\u7AE0\uFF1A\u54CD\u5E94\u5F0F\u7CFB\u7EDF

Vue 3 \u7684\u54CD\u5E94\u5F0F\u7CFB\u7EDF\u4F7F\u7528 Proxy \u5B9E\u73B0\uFF0C\u76F8\u6BD4 Vue 2 \u7684 Object.defineProperty\uFF0C\u5B83\u63D0\u4F9B\u4E86\u66F4\u5168\u9762\u7684\u54CD\u5E94\u5F0F\u652F\u6301\uFF0C\u5305\u62EC\uFF1A

- \u652F\u6301\u6570\u7EC4\u7D22\u5F15\u548C length \u5C5E\u6027\u7684\u54CD\u5E94\u5F0F
- \u652F\u6301 Map\u3001Set \u7B49\u6570\u636E\u7ED3\u6784
- \u652F\u6301\u5BF9\u8C61\u5C5E\u6027\u7684\u6DFB\u52A0\u548C\u5220\u9664

## \u7B2C\u4E94\u7AE0\uFF1A\u7EC4\u4EF6\u901A\u4FE1

### 5.1 \u7236\u5B50\u7EC4\u4EF6\u901A\u4FE1

- props\uFF1A\u7236\u7EC4\u4EF6\u5411\u5B50\u7EC4\u4EF6\u4F20\u9012\u6570\u636E
- emit\uFF1A\u5B50\u7EC4\u4EF6\u5411\u7236\u7EC4\u4EF6\u4F20\u9012\u4E8B\u4EF6

### 5.2 \u8DE8\u7EC4\u4EF6\u901A\u4FE1

- provide/inject\uFF1A\u7956\u5148\u7EC4\u4EF6\u5411\u540E\u4EE3\u7EC4\u4EF6\u4F20\u9012\u6570\u636E
- Pinia\uFF1A\u72B6\u6001\u7BA1\u7406\u5E93

## \u7B2C\u516D\u7AE0\uFF1A\u5B9E\u6218\u9879\u76EE

\u901A\u8FC7\u4E00\u4E2A\u5B9E\u9645\u7684\u9879\u76EE\uFF0C\u6211\u4EEC\u5C06\u5B66\u4E60\u5982\u4F55\u4F7F\u7528 Vue 3 \u6784\u5EFA\u5B8C\u6574\u7684\u5E94\u7528\uFF0C\u5305\u62EC\uFF1A

- \u8DEF\u7531\u7BA1\u7406
- \u72B6\u6001\u7BA1\u7406
- \u8868\u5355\u5904\u7406
- API \u8C03\u7528
- \u90E8\u7F72\u4E0A\u7EBF

## \u7B2C\u4E03\u7AE0\uFF1A\u6027\u80FD\u4F18\u5316

Vue 3 \u63D0\u4F9B\u4E86\u8BB8\u591A\u6027\u80FD\u4F18\u5316\u7684\u65B9\u6CD5\uFF0C\u5305\u62EC\uFF1A

- \u7F16\u8BD1\u4F18\u5316\uFF1A\u9759\u6001\u5206\u6790\u3001\u6811\u6447\u7B49
- \u6E32\u67D3\u4F18\u5316\uFF1A\u865A\u62DF DOM \u4F18\u5316\u3001\u6309\u9700\u66F4\u65B0\u7B49
- \u8FD0\u884C\u65F6\u4F18\u5316\uFF1A\u54CD\u5E94\u5F0F\u7CFB\u7EDF\u4F18\u5316\u3001\u5185\u5B58\u7BA1\u7406\u7B49

## \u7B2C\u516B\u7AE0\uFF1A\u6700\u4F73\u5B9E\u8DF5

- \u4EE3\u7801\u7EC4\u7EC7\uFF1A\u4F7F\u7528 Composition API \u6309\u529F\u80FD\u7EC4\u7EC7\u4EE3\u7801
- \u7EC4\u4EF6\u8BBE\u8BA1\uFF1A\u4FDD\u6301\u7EC4\u4EF6\u5C0F\u5DE7\u3001\u4E13\u6CE8
- \u6027\u80FD\u4F18\u5316\uFF1A\u5408\u7406\u4F7F\u7528\u54CD\u5E94\u5F0F API\u3001\u907F\u514D\u4E0D\u5FC5\u8981\u7684\u6E32\u67D3
- \u7C7B\u578B\u5B89\u5168\uFF1A\u4F7F\u7528 TypeScript \u63D0\u9AD8\u4EE3\u7801\u8D28\u91CF

## \u7B2C\u4E5D\u7AE0\uFF1A\u5E38\u89C1\u95EE\u9898\u4E0E\u89E3\u51B3\u65B9\u6848

- \u54CD\u5E94\u5F0F\u6570\u636E\u4E0D\u66F4\u65B0
- \u7EC4\u4EF6\u751F\u547D\u5468\u671F\u94A9\u5B50\u4E0D\u6267\u884C
- \u8DEF\u7531\u5BFC\u822A\u95EE\u9898
- \u72B6\u6001\u7BA1\u7406\u95EE\u9898

## \u7B2C\u5341\u7AE0\uFF1A\u672A\u6765\u5C55\u671B

Vue 3 \u662F Vue.js \u6846\u67B6\u7684\u4E00\u4E2A\u91CD\u8981\u91CC\u7A0B\u7891\uFF0C\u5B83\u4E3A\u6211\u4EEC\u63D0\u4F9B\u4E86\u66F4\u5F3A\u5927\u3001\u66F4\u7075\u6D3B\u7684\u5DE5\u5177\u6765\u6784\u5EFA\u73B0\u4EE3\u5316\u7684\u524D\u7AEF\u5E94\u7528\u3002\u968F\u7740\u751F\u6001\u7CFB\u7EDF\u7684\u4E0D\u65AD\u5B8C\u5584\uFF0CVue 3 \u5C06\u6210\u4E3A\u524D\u7AEF\u5F00\u53D1\u7684\u91CD\u8981\u9009\u62E9\u3002`,fileType:"PDF",userName:"\u5F20\u8001\u5E08",createTime:new Date().toISOString(),categoryName:"\u524D\u7AEF\u5F00\u53D1",tags:[{id:1,name:"Vue"},{id:2,name:"\u524D\u7AEF"},{id:3,name:"JavaScript"}],fileSize:1024*1024*5,downloadCount:567,viewCount:1234,score:4.8,fileName:"vue3-tutorial.pdf"},C.value=[{id:1,userName:"\u5B66\u751FA",score:5,content:"\u975E\u5E38\u597D\u7684\u6559\u7A0B\uFF0C\u8BB2\u89E3\u6E05\u6670\uFF0C\u5B9E\u4F8B\u4E30\u5BCC\uFF01",createTime:new Date().toISOString()},{id:2,userName:"\u5B66\u751FB",score:4,content:"\u5185\u5BB9\u5168\u9762\uFF0C\u9002\u5408\u521D\u5B66\u8005",createTime:new Date().toISOString()}]};return Z(()=>{J()}),(o,e)=>{const _=d("el-tag"),i=d("el-icon"),f=d("el-empty"),p=d("el-button"),y=d("el-dialog"),S=d("el-rate"),N=d("el-card"),T=d("el-form-item"),K=d("el-input"),Q=d("el-form");return c(),A("div",oe,[a.value?(c(),V(N,{key:0,class:"resource-card"},{header:l(()=>[t("div",se,[t("h2",null,r(a.value.title),1),s(_,null,{default:l(()=>[u(r(a.value.fileType),1)]),_:1})])]),default:l(()=>[t("div",le,[t("div",ae,[e[6]||(e[6]=t("span",{class:"label"},"\u4E0A\u4F20\u8005\uFF1A",-1)),t("span",ne,r(a.value.userName),1)]),t("div",re,[e[7]||(e[7]=t("span",{class:"label"},"\u4E0A\u4F20\u65F6\u95F4\uFF1A",-1)),t("span",ue,r(R(a.value.createTime)),1)]),t("div",ce,[e[8]||(e[8]=t("span",{class:"label"},"\u5206\u7C7B\uFF1A",-1)),t("span",ie,r(a.value.categoryName),1)]),t("div",de,[e[9]||(e[9]=t("span",{class:"label"},"\u6807\u7B7E\uFF1A",-1)),t("span",pe,[(c(!0),A(j,null,B(a.value.tags,n=>(c(),V(_,{key:n.id,size:"small",style:{"margin-right":"5px"}},{default:l(()=>[u(r(n.name),1)]),_:2},1024))),128))])]),t("div",me,[e[10]||(e[10]=t("span",{class:"label"},"\u6587\u4EF6\u5927\u5C0F\uFF1A",-1)),t("span",ve,r(z(a.value.fileSize)),1)]),t("div",_e,[e[11]||(e[11]=t("span",{class:"label"},"\u7EDF\u8BA1\uFF1A",-1)),t("span",fe,[s(i,null,{default:l(()=>[s(g(L))]),_:1}),u(" "+r(a.value.downloadCount)+" \u4E0B\u8F7D ",1),s(i,null,{default:l(()=>[s(g(O))]),_:1}),u(" "+r(a.value.viewCount)+" \u6D4F\u89C8 ",1),s(i,null,{default:l(()=>[s(g(F))]),_:1}),u(" "+r(a.value.score)+" \u8BC4\u5206 ",1)])])]),t("div",ge,[e[12]||(e[12]=t("h3",null,"\u8D44\u6E90\u63CF\u8FF0",-1)),t("p",null,r(a.value.description),1)]),t("div",ye,[e[13]||(e[13]=t("h3",null,"\u8D44\u6E90\u6B63\u6587",-1)),a.value.content?(c(),A("div",Ve,r(a.value.content),1)):(c(),V(f,{key:1,description:"\u6682\u65E0\u6B63\u6587\u5185\u5BB9"}))]),t("div",we,[s(p,{type:"primary",onClick:q,size:"large"},{default:l(()=>[s(i,null,{default:l(()=>[s(g(L))]),_:1}),e[14]||(e[14]=u(" \u4E0B\u8F7D\u8D44\u6E90 ",-1))]),_:1}),s(p,{type:"success",onClick:$,size:"large"},{default:l(()=>[s(i,null,{default:l(()=>[s(g(O))]),_:1}),e[15]||(e[15]=u(" \u9884\u89C8\u8D44\u6E90 ",-1))]),_:1}),s(p,{onClick:G,type:P.value?"danger":"default"},{default:l(()=>[s(i,null,{default:l(()=>[s(g(F))]),_:1}),u(" "+r(P.value?"\u53D6\u6D88\u6536\u85CF":"\u6536\u85CF"),1)]),_:1},8,["type"]),s(p,{onClick:e[0]||(e[0]=n=>w.value=!0)},{default:l(()=>[s(i,null,{default:l(()=>[s(g(te))]),_:1}),e[16]||(e[16]=u(" \u8BC4\u4EF7 ",-1))]),_:1})]),s(y,{modelValue:h.value,"onUpdate:modelValue":e[1]||(e[1]=n=>h.value=n),title:"\u8D44\u6E90\u9884\u89C8",width:"80%",top:"5vh"},{default:l(()=>[t("div",be,[b.value?(c(),A("iframe",{key:0,src:b.value,width:"100%",height:"600px",frameborder:"0"},null,8,ke)):(c(),V(f,{key:1,description:"\u9884\u89C8\u52A0\u8F7D\u4E2D..."}))])]),_:1},8,["modelValue"]),t("div",Ae,[e[17]||(e[17]=t("h3",null,"\u8BC4\u4EF7",-1)),C.value.length===0?(c(),V(f,{key:0,description:"\u6682\u65E0\u8BC4\u4EF7"})):(c(!0),A(j,{key:1},B(C.value,n=>(c(),V(N,{key:n.id,class:"comment-card"},{default:l(()=>[t("div",Ie,[t("span",Pe,r(n.userName),1),t("span",he,r(R(n.createTime)),1)]),t("div",Ce,[t("div",De,[s(S,{modelValue:n.score,"onUpdate:modelValue":W=>n.score=W,disabled:""},null,8,["modelValue","onUpdate:modelValue"])]),t("p",null,r(n.content),1)])]),_:2},1024))),128))])]),_:1})):ee("",!0),s(y,{modelValue:w.value,"onUpdate:modelValue":e[5]||(e[5]=n=>w.value=n),title:"\u8BC4\u4EF7\u8D44\u6E90"},{footer:l(()=>[t("span",Ue,[s(p,{onClick:e[4]||(e[4]=n=>w.value=!1)},{default:l(()=>[...e[18]||(e[18]=[u("\u53D6\u6D88",-1)])]),_:1}),s(p,{type:"primary",onClick:H},{default:l(()=>[...e[19]||(e[19]=[u("\u63D0\u4EA4",-1)])]),_:1})])]),default:l(()=>[s(Q,{model:k.value,rules:E,ref_key:"commentFormRef",ref:D},{default:l(()=>[s(T,{label:"\u8BC4\u5206",prop:"score"},{default:l(()=>[s(S,{modelValue:k.value.score,"onUpdate:modelValue":e[2]||(e[2]=n=>k.value.score=n)},null,8,["modelValue"])]),_:1}),s(T,{label:"\u8BC4\u4EF7\u5185\u5BB9",prop:"content"},{default:l(()=>[s(K,{modelValue:k.value.content,"onUpdate:modelValue":e[3]||(e[3]=n=>k.value.content=n),type:"textarea",placeholder:"\u8BF7\u8F93\u5165\u8BC4\u4EF7\u5185\u5BB9"},null,8,["modelValue"])]),_:1})]),_:1},8,["model"])]),_:1},8,["modelValue"]),e[20]||(e[20]=t("div",{class:"more-resources-link"},[t("p",null,[u("\u5982\u9700\u66F4\u591A\u5185\u5BB9\uFF0C\u53EF\u524D\u5F80 "),t("a",{href:"https://www.googleapis.com/books/v1",target:"_blank",class:"link-text"},"Google Books API")])],-1))])}}},je=X(Re,[["__scopeId","data-v-80eb28b1"]]);export{je as default};
