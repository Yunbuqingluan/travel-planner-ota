(function(){
'use strict';
var BASE='/vlog/api', SITE='vlog', COVER='▶';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){return fetch(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function myOpenid(){return ($('who')&&$('who').textContent!=='未登录')?$('who').textContent:('guest-'+SITE);}
var id=Number(new URLSearchParams(location.search).get('id')||0);
api('/contents?id='+id).then(function(j){
var c=j.code==='SUCCESS'?j.data:null;
if(!c){$('detail').innerHTML='<div class="empty">内容不存在 <a href="index.html">返回列表</a></div>';return;}
post('/track',{openid:myOpenid(),site:SITE,eventType:'VIEW',destination:c.destination||'',refId:c.id});
var media='';

if(c.videoUrl){media='<div class="video-box"><video controls src="'+esc(c.videoUrl)+'"></video></div><p class="muted">视频地址：<a href="'+esc(c.videoUrl)+'" target="_blank">'+esc(c.videoUrl)+'</a></p>';}

$('detail').innerHTML='<div class="detail-cover">'+COVER+'</div><div class="detail-info"><span class="tag">'+esc(c.destination||SITE)+'</span>'+
'<h2>'+esc(c.title)+'</h2><p class="muted">'+esc(c.summary||'')+'</p>'+media+
'<div class="detail-body">'+(c.body?c.body:'<p>暂无详情文本</p>')+'</div>'+
'<a href="index.html" class="btn light">← 返回列表</a></div>';
});
})();
