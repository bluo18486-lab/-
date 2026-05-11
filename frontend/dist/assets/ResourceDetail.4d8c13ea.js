import{_ as re,C as ne,r as _,I as ie,h as ce,a as f,o as m,c as P,e as C,w as a,k as ue,b as s,f as o,g as c,t as n,F as z,d as E,i as g,E as i,l as H,v as J,H as $,J as de,K as pe}from"./index.d39b8607.js";import{r as x,f as S,b as R,d as q}from"./index.4bf7061a.js";import{g as me}from"./marked.esm.79068e27.js";import"./index.ca7dabc5.js";const ve={class:"resource-detail"},_e={class:"resource-main"},fe={class:"resource-cover"},ge=["src"],ye={class:"resource-content-right"},ke={class:"resource-header"},we={class:"subtitle"},Ve={class:"resource-info"},he={class:"info-item"},Ce={class:"value"},be={class:"info-item"},Ae={class:"value"},Ie={class:"info-item"},Pe={class:"value"},De={class:"info-item"},Ue={class:"value"},xe={class:"info-item"},Se={class:"value"},Re={class:"info-item"},Le={class:"value"},Ne={class:"resource-description"},Te={class:"resource-content"},je=["innerHTML"],Be={class:"resource-actions"},Fe={class:"preview-container"},Me=["src"],Oe={class:"resource-comments"},ze={class:"comment-header"},Ee={class:"comment-user"},He={class:"comment-time"},Je={class:"comment-content"},$e={class:"comment-score"},qe={class:"comment-actions"},Ke={class:"dialog-footer"},Ge={__name:"ResourceDetail",setup(Qe){const K=ne(),u=_(K.params.id),r=_(null),b=_([]),w=_(!1),A=_(!1),D=_(!1),I=_(""),U=_(null),V=_(!1),L=ie(()=>{var t;if(!((t=r.value)!=null&&t.content))return"";let e=r.value.content;try{const d=JSON.parse(e);typeof d=="string"&&(e=d)}catch{}return e=e.replace(/\\n/g,`
`).replace(/\\t/g,"	").replace(/\\\\/g,"\\").replace(/\\\"/g,'"').replace(/\\'/g,"'"),me(e)}),y=_({score:5,content:""}),G={score:[{required:!0,message:"\u8BF7\u9009\u62E9\u8BC4\u5206",trigger:"change"}],content:[{required:!0,message:"\u8BF7\u8F93\u5165\u8BC4\u4EF7\u5185\u5BB9",trigger:"blur"}]},N=e=>new Date(e).toLocaleString(),Q=e=>e<1024?e+" B":e<1024*1024?(e/1024).toFixed(2)+" KB":(e/(1024*1024)).toFixed(2)+" MB",W=async()=>{if(!V.value)try{V.value=!0,console.log("\u8C03\u7528 API \u4E0B\u8F7D\u8D44\u6E90\uFF0C\u8D44\u6E90ID:",u.value);const e=await x.download(u.value);console.log("\u4E0B\u8F7D API \u54CD\u5E94:",e);const t=e.data||e;if(((e.headers||{})["content-type"]||"").includes("text/html")){i.warning("\u6587\u4EF6\u4E0D\u5B58\u5728\uFF0C\u5F53\u524D\u4F7F\u7528\u7684\u662F\u793A\u4F8B\u6570\u636E");return}const k=new Blob([t],{type:"application/octet-stream"}),v=URL.createObjectURL(k),h=document.createElement("a");h.href=v,h.download=r.value.fileName||"download",h.click(),URL.revokeObjectURL(v),i.success("\u4E0B\u8F7D\u6210\u529F")}catch(e){console.error("\u4E0B\u8F7D\u5931\u8D25",e),console.error("\u9519\u8BEF\u8BE6\u60C5:",e.message,e.stack),i.error("\u4E0B\u8F7D\u5931\u8D25")}finally{V.value=!1}},X=async()=>{var e;try{D.value=!0,I.value="",console.log("\u8C03\u7528 API \u9884\u89C8\u8D44\u6E90\uFF0C\u8D44\u6E90ID:",u.value);const t=await x.preview(u.value);console.log("\u9884\u89C8 API \u54CD\u5E94:",t);let d;t.data?d=t.data:d=t;const p=new Blob([d],{type:((e=t.headers)==null?void 0:e["content-type"])||"text/html"}),k=URL.createObjectURL(p);I.value=k,console.log("\u9884\u89C8 URL:",I.value)}catch(t){console.error("\u9884\u89C8\u5931\u8D25",t),console.error("\u9519\u8BEF\u8BE6\u60C5:",t.message,t.stack),i.error("\u9884\u89C8\u5931\u8D25"),D.value=!1}},Y=async()=>{try{if(w.value){const e=await S.remove(u.value);e.code===200?(w.value=!1,i.success("\u53D6\u6D88\u6536\u85CF\u6210\u529F")):i.error(e.message||"\u53D6\u6D88\u6536\u85CF\u5931\u8D25")}else{const e=await S.add(u.value);e.code===200?(w.value=!0,i.success("\u6536\u85CF\u6210\u529F")):i.error(e.message||"\u6536\u85CF\u5931\u8D25")}}catch(e){console.error("\u64CD\u4F5C\u5931\u8D25",e),i.error("\u64CD\u4F5C\u5931\u8D25\uFF0C\u8BF7\u91CD\u8BD5")}},Z=async()=>{try{const e=await S.isFavorite(u.value);e.code===200&&(w.value=e.data||!1)}catch(e){console.error("\u68C0\u67E5\u6536\u85CF\u72B6\u6001\u5931\u8D25",e)}},ee=async e=>{try{if(e.liked){const t=await R.unlike(e.id);t.code===200?(e.liked=!1,e.likeCount=t.data.likeCount||0):i.error(t.message||"\u53D6\u6D88\u70B9\u8D5E\u5931\u8D25")}else{const t=await R.like(e.id);t.code===200?(e.liked=!0,e.likeCount=t.data.likeCount||0):i.error(t.message||"\u70B9\u8D5E\u5931\u8D25")}}catch(t){console.error("\u70B9\u8D5E\u64CD\u4F5C\u5931\u8D25",t),i.error("\u64CD\u4F5C\u5931\u8D25\uFF0C\u8BF7\u91CD\u8BD5")}},te=async()=>{try{for(const e of b.value){const t=await R.isLiked(e.id);t.code===200&&(e.liked=t.data.liked||!1,e.likeCount=t.data.likeCount||0)}}catch(e){console.error("\u52A0\u8F7D\u8BC4\u8BBA\u70B9\u8D5E\u72B6\u6001\u5931\u8D25",e)}},oe=async()=>{if(!!U.value)try{await U.value.validate();const e=await q.add(u.value,y.value);e.code===200?(A.value=!1,i.success("\u8BC4\u4EF7\u6210\u529F"),await T(),y.value={score:5,content:""}):i.error(e.message||"\u8BC4\u4EF7\u5931\u8D25")}catch(e){console.error("\u8BC4\u4EF7\u5931\u8D25",e),i.error("\u8BC4\u4EF7\u5931\u8D25\uFF0C\u8BF7\u91CD\u8BD5")}},T=async()=>{try{const e=await q.getList(u.value,{page:1,size:10});e.code===200&&(b.value=e.data.records||[],await te())}catch(e){console.error("\u52A0\u8F7D\u8BC4\u8BBA\u5931\u8D25",e)}},se=async()=>{try{console.log("\u8C03\u7528 API \u52A0\u8F7D\u8D44\u6E90\u8BE6\u60C5\uFF0C\u8D44\u6E90ID:",u.value);const e=await x.getDetail(u.value);console.log("\u8D44\u6E90\u8BE6\u60C5 API \u54CD\u5E94:",e),e&&e.code===200&&e.data?(r.value=e.data,console.log("\u8D44\u6E90\u8BE6\u60C5\u6570\u636E:",r.value)):(console.log("API \u8FD4\u56DE\u6570\u636E\u4E3A\u7A7A\uFF0C\u4F7F\u7528\u6A21\u62DF\u6570\u636E"),j()),await T(),await Z()}catch(e){console.error("\u52A0\u8F7D\u8D44\u6E90\u8BE6\u60C5\u5931\u8D25",e),console.error("\u9519\u8BEF\u8BE6\u60C5:",e.message,e.stack),j()}console.log("\u6700\u7EC8resource\u503C:",r.value)},j=()=>{r.value={id:u.value,title:"Vue 3 \u5B9E\u6218\u6559\u7A0B",description:"\u4ECE\u96F6\u5F00\u59CB\u5B66\u4E60 Vue 3\uFF0C\u638C\u63E1\u7EC4\u5408\u5F0F API \u548C\u6700\u65B0\u7279\u6027\u3002\u672C\u6559\u7A0B\u6DB5\u76D6\u4E86 Vue 3 \u7684\u6838\u5FC3\u6982\u5FF5\uFF0C\u5305\u62EC Composition API\u3001\u54CD\u5E94\u5F0F\u7CFB\u7EDF\u3001\u7EC4\u4EF6\u901A\u4FE1\u7B49\u5185\u5BB9\u3002\u901A\u8FC7\u5927\u91CF\u7684\u5B9E\u4F8B\u548C\u7EC3\u4E60\uFF0C\u5E2E\u52A9\u4F60\u5FEB\u901F\u638C\u63E1 Vue 3 \u7684\u5F00\u53D1\u6280\u5DE7\u3002",content:`# Vue 3 \u5B9E\u6218\u6559\u7A0B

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

Vue 3 \u662F Vue.js \u6846\u67B6\u7684\u4E00\u4E2A\u91CD\u8981\u91CC\u7A0B\u7891\uFF0C\u5B83\u4E3A\u6211\u4EEC\u63D0\u4F9B\u4E86\u66F4\u5F3A\u5927\u3001\u66F4\u7075\u6D3B\u7684\u5DE5\u5177\u6765\u6784\u5EFA\u73B0\u4EE3\u5316\u7684\u524D\u7AEF\u5E94\u7528\u3002\u968F\u7740\u751F\u6001\u7CFB\u7EDF\u7684\u4E0D\u65AD\u5B8C\u5584\uFF0CVue 3 \u5C06\u6210\u4E3A\u524D\u7AEF\u5F00\u53D1\u7684\u91CD\u8981\u9009\u62E9\u3002`,coverUrl:"https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vue%203%20tutorial%20book%20cover%20with%20modern%20design&image_size=portrait_4_3",fileType:"PDF",userName:"\u5F20\u8001\u5E08",createTime:new Date().toISOString(),categoryName:"\u524D\u7AEF\u5F00\u53D1",tags:[{id:1,name:"Vue"},{id:2,name:"\u524D\u7AEF"},{id:3,name:"JavaScript"}],fileSize:1024*1024*5,downloadCount:567,viewCount:1234,score:4.8,fileName:"vue3-tutorial.pdf"},b.value=[{id:1,userName:"\u5B66\u751FA",score:5,content:"\u975E\u5E38\u597D\u7684\u6559\u7A0B\uFF0C\u8BB2\u89E3\u6E05\u6670\uFF0C\u5B9E\u4F8B\u4E30\u5BCC\uFF01",createTime:new Date().toISOString()},{id:2,userName:"\u5B66\u751FB",score:4,content:"\u5185\u5BB9\u5168\u9762\uFF0C\u9002\u5408\u521D\u5B66\u8005",createTime:new Date().toISOString()}]};return ce(()=>{se()}),(e,t)=>{const d=f("el-tag"),p=f("el-icon"),k=f("el-empty"),v=f("el-button"),h=f("el-dialog"),B=f("el-rate"),F=f("el-card"),M=f("el-form-item"),ae=f("el-input"),le=f("el-form");return m(),P("div",ve,[r.value?(m(),C(F,{key:0,class:"resource-card"},{default:a(()=>[o("div",_e,[o("div",fe,[o("img",{src:r.value.coverUrl||"https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=book%20cover%20with%20modern%20design&image_size=portrait_4_3",alt:"\u5C01\u9762",class:"cover-image"},null,8,ge)]),o("div",ye,[o("div",ke,[o("h1",null,n(r.value.title),1),o("p",we,"\u638C\u63E1"+n(r.value.title)+"\u6838\u5FC3\u77E5\u8BC6\uFF0C\u63D0\u5347\u4E13\u4E1A\u6280\u80FD",1),s(d,{class:"file-type-tag"},{default:a(()=>[c(n(r.value.fileType),1)]),_:1})]),o("div",Ve,[o("div",he,[t[6]||(t[6]=o("span",{class:"label"},"\u4E0A\u4F20\u8005\uFF1A",-1)),o("span",Ce,n(r.value.userName),1)]),o("div",be,[t[7]||(t[7]=o("span",{class:"label"},"\u4E0A\u4F20\u65F6\u95F4\uFF1A",-1)),o("span",Ae,n(N(r.value.createTime)),1)]),o("div",Ie,[t[8]||(t[8]=o("span",{class:"label"},"\u5206\u7C7B\uFF1A",-1)),o("span",Pe,n(r.value.categoryName),1)]),o("div",De,[t[9]||(t[9]=o("span",{class:"label"},"\u6807\u7B7E\uFF1A",-1)),o("span",Ue,[(m(!0),P(z,null,E(r.value.tags,l=>(m(),C(d,{key:l.id,size:"small",style:{"margin-right":"5px"}},{default:a(()=>[c(n(l.name),1)]),_:2},1024))),128))])]),o("div",xe,[t[10]||(t[10]=o("span",{class:"label"},"\u6587\u4EF6\u5927\u5C0F\uFF1A",-1)),o("span",Se,n(Q(r.value.fileSize)),1)]),o("div",Re,[t[11]||(t[11]=o("span",{class:"label"},"\u7EDF\u8BA1\uFF1A",-1)),o("span",Le,[s(p,null,{default:a(()=>[s(g(H))]),_:1}),c(" "+n(r.value.downloadCount)+" \u4E0B\u8F7D ",1),s(p,null,{default:a(()=>[s(g(J))]),_:1}),c(" "+n(r.value.viewCount)+" \u6D4F\u89C8 ",1),s(p,null,{default:a(()=>[s(g($))]),_:1}),c(" "+n(r.value.score)+" \u8BC4\u5206 ",1)])])])])]),o("div",Ne,[t[12]||(t[12]=o("h3",null,"\u8D44\u6E90\u63CF\u8FF0",-1)),o("p",null,n(r.value.description),1)]),o("div",Te,[t[13]||(t[13]=o("h3",null,"\u8D44\u6E90\u6B63\u6587",-1)),L.value?(m(),P("div",{key:0,class:"content-body",innerHTML:L.value},null,8,je)):(m(),C(k,{key:1,description:"\u6682\u65E0\u6B63\u6587\u5185\u5BB9"}))]),o("div",Be,[s(v,{type:"primary",onClick:W,size:"large",disabled:V.value,loading:V.value},{default:a(()=>[s(p,null,{default:a(()=>[s(g(H))]),_:1}),c(" "+n(V.value?"\u4E0B\u8F7D\u4E2D...":"\u4E0B\u8F7D\u8D44\u6E90"),1)]),_:1},8,["disabled","loading"]),s(v,{type:"success",onClick:X,size:"large"},{default:a(()=>[s(p,null,{default:a(()=>[s(g(J))]),_:1}),t[14]||(t[14]=c(" \u9884\u89C8\u8D44\u6E90 ",-1))]),_:1}),s(v,{onClick:Y,type:w.value?"danger":"default"},{default:a(()=>[s(p,null,{default:a(()=>[s(g($))]),_:1}),c(" "+n(w.value?"\u53D6\u6D88\u6536\u85CF":"\u6536\u85CF"),1)]),_:1},8,["type"]),s(v,{onClick:t[0]||(t[0]=l=>A.value=!0)},{default:a(()=>[s(p,null,{default:a(()=>[s(g(de))]),_:1}),t[15]||(t[15]=c(" \u8BC4\u4EF7 ",-1))]),_:1})]),s(h,{modelValue:D.value,"onUpdate:modelValue":t[1]||(t[1]=l=>D.value=l),title:"\u8D44\u6E90\u9884\u89C8",width:"80%",top:"5vh"},{default:a(()=>[o("div",Fe,[I.value?(m(),P("iframe",{key:0,src:I.value,width:"100%",height:"600px",frameborder:"0"},null,8,Me)):(m(),C(k,{key:1,description:"\u9884\u89C8\u52A0\u8F7D\u4E2D..."}))])]),_:1},8,["modelValue"]),o("div",Oe,[t[16]||(t[16]=o("h3",null,"\u8BC4\u4EF7",-1)),b.value.length===0?(m(),C(k,{key:0,description:"\u6682\u65E0\u8BC4\u4EF7"})):(m(!0),P(z,{key:1},E(b.value,l=>(m(),C(F,{key:l.id,class:"comment-card"},{default:a(()=>[o("div",ze,[o("span",Ee,n(l.userName),1),o("span",He,n(N(l.createTime)),1)]),o("div",Je,[o("div",$e,[s(B,{modelValue:l.score,"onUpdate:modelValue":O=>l.score=O,disabled:""},null,8,["modelValue","onUpdate:modelValue"])]),o("p",null,n(l.content),1)]),o("div",qe,[s(v,{onClick:O=>ee(l),type:l.liked?"primary":"default",size:"small",class:"like-button"},{default:a(()=>[s(p,null,{default:a(()=>[s(g(pe))]),_:1}),c(" "+n(l.likeCount||0),1)]),_:2},1032,["onClick","type"])])]),_:2},1024))),128))])]),_:1})):ue("",!0),s(h,{modelValue:A.value,"onUpdate:modelValue":t[5]||(t[5]=l=>A.value=l),title:"\u8BC4\u4EF7\u8D44\u6E90"},{footer:a(()=>[o("span",Ke,[s(v,{onClick:t[4]||(t[4]=l=>A.value=!1)},{default:a(()=>[...t[17]||(t[17]=[c("\u53D6\u6D88",-1)])]),_:1}),s(v,{type:"primary",onClick:oe},{default:a(()=>[...t[18]||(t[18]=[c("\u63D0\u4EA4",-1)])]),_:1})])]),default:a(()=>[s(le,{model:y.value,rules:G,ref_key:"commentFormRef",ref:U},{default:a(()=>[s(M,{label:"\u8BC4\u5206",prop:"score"},{default:a(()=>[s(B,{modelValue:y.value.score,"onUpdate:modelValue":t[2]||(t[2]=l=>y.value.score=l)},null,8,["modelValue"])]),_:1}),s(M,{label:"\u8BC4\u4EF7\u5185\u5BB9",prop:"content"},{default:a(()=>[s(ae,{modelValue:y.value.content,"onUpdate:modelValue":t[3]||(t[3]=l=>y.value.content=l),type:"textarea",placeholder:"\u8BF7\u8F93\u5165\u8BC4\u4EF7\u5185\u5BB9"},null,8,["modelValue"])]),_:1})]),_:1},8,["model"])]),_:1},8,["modelValue"]),t[19]||(t[19]=o("div",{class:"more-resources-link"},[o("p",null,[c("\u5982\u9700\u66F4\u591A\u5185\u5BB9\uFF0C\u53EF\u524D\u5F80 "),o("a",{href:"https://www.googleapis.com/books/v1",target:"_blank",class:"link-text"},"Google Books API")])],-1))])}}},et=re(Ge,[["__scopeId","data-v-d210a9cd"]]);export{et as default};
