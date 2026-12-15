(function(){
'use strict';
var TA=window.TravelAuth;
function uid(){return (TA&&TA.openid())||('guest-vlog');}

var BASE='/vlog/api', SITE='vlog', COVER='▶';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){var f=(TA&&TA.apiFetch)?TA.apiFetch:fetch;return f(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function myOpenid(){return uid();}
var id=Number(new URLSearchParams(location.search).get('id')||0);
var m4promo=new URLSearchParams(location.search).get('promo')||'';if(m4promo)localStorage.setItem('m4_promo',m4promo);
api('/contents?id='+id).then(function(j){
var c=j.code==='SUCCESS'?j.data:null;
if(!c){$('detail').innerHTML='<div class="empty">内容不存在 <a href="index.html">返回列表</a></div>';return;}
post('/track',{openid:myOpenid(),site:SITE,eventType:'VIEW',destination:c.destination||'',refId:c.id});
var media='';

if(c.videoUrl){media='<div class="video-box"><iframe class="bili-player" src="'+esc(c.videoUrl)+'" scrolling="no" frameborder="0" framespacing="0" allowfullscreen="true" allow="autoplay; fullscreen; encrypted-media" referrerpolicy="no-referrer"></iframe></div><p class="muted">视频来源：哔哩哔哩 · 点击播放器全屏观看</p>';}

$('detail').innerHTML='<div class="detail-cover">'+window.coverHtml(c.coverUrl,COVER)+'</div><div class="detail-info"><span class="tag">'+esc(c.destination||SITE)+'</span>'+
'<h2>'+esc(c.title)+'</h2>'+
'<p class="detail-meta">👤 '+esc(c.authorName||'旅行作者')+' · 🕒 '+esc(c.createdAt||' recently')+' · 👁 '+Number(c.viewCount||0).toLocaleString()+' 次播放'+(c.duration?' · ⏱ '+esc(c.duration):'')+'</p>'+
'<p class="muted">'+esc(c.summary||'')+'</p>'+media+
'<div class="detail-body">'+(c.body?c.body:'<p>暂无详情文本</p>')+'</div>'+
'<button id="btn-fav" class="btn ghost">☆ 收藏</button> <a href="index.html" class="btn light">← 返回列表</a></div>';
});
if(window.Engagement){Engagement.track(id);var f=$('btn-fav');if(f)f.onclick=function(){Engagement.toggle(id);};}
if(TA)TA.renderHeader();
})();
