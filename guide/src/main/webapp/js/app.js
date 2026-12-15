(function(){
'use strict';
var TA=window.TravelAuth;
function uid(){return (TA&&TA.openid())||('guest-guide');}

var BASE='/guide/api', SITE='guide', COVER='📖';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){var f=(TA&&TA.apiFetch)?TA.apiFetch:fetch;return f(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function myOpenid(){return uid();}




function reportView(c){post('/track',{openid:myOpenid(),site:SITE,eventType:'VIEW',destination:c.destination||'',refId:c.id});}
function load(dest){
$('content-list').innerHTML='<div class="loading">加载中…</div>';
api('/contents'+(dest?'?dest='+encodeURIComponent(dest):'')).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
$('content-count').textContent=list.length;
if(!list.length){$('content-list').innerHTML='<div class="empty">暂无内容，换个目的地试试</div>';return;}
$('content-list').innerHTML=list.map(function(c){
return '<article class="card"><div class="card-cover">'+window.coverHtml(c.coverUrl,COVER)+'<span class="ctag">攻略</span></div>'+
'<div class="card-body"><h3>'+esc(c.title)+'</h3><p class="summary">'+esc(c.summary||'')+'</p>'+
'<div class="card-foot"><span class="city">'+esc(c.destination||'')+'</span><button class="btn primary small detail-btn" data-id="'+c.id+'">查看详情 →</button><button class="btn ghost small fav-btn" data-id="'+c.id+'">☆</button></div></div></article>';
}).join('');
document.querySelectorAll('.detail-btn').forEach(function(b){b.onclick=function(){window.location.href='detail.html?id='+b.getAttribute('data-id');};});
if(window.Engagement)document.querySelectorAll('.fav-btn').forEach(function(b){b.onclick=function(){Engagement.toggle(Number(b.getAttribute('data-id')));};});
});}
function loadRec(){
api('/recommend').then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
if(!$('rec-list'))return;
$('rec-list').innerHTML=list.length?list.slice(0,6).map(function(r){
var tag=r.site==='ota'?'OTA':(r.site==='guide'?'攻略':'Vlog');
return '<article class="card"><div class="card-cover" style="background:linear-gradient(135deg,#FF8F00,#FFB74D)">✨<span class="ctag">推荐</span></div>'+
'<div class="card-body"><h3>'+esc(r.title)+'</h3><p class="summary"><span class="tag">'+tag+'</span> '+esc(r.destination||'')+'</p>'+
'<div class="card-foot"><span class="muted">跨平台推荐</span><button class="btn primary small rec-click" data-id="'+r.id+'" data-site="'+esc(r.site)+'" data-ref="'+r.refId+'" data-promo="'+esc(r.promoCode||'')+'">查看详情</button></div></div></article>';
}).join(''):'<div class="empty">暂无推荐</div>';
document.querySelectorAll('.rec-click').forEach(function(b){b.onclick=function(){
if(TA&&!TA.isLogin()){toast('请先登录再查看推荐详情',false);return;}
var promo=b.getAttribute('data-promo')||'';if(promo)localStorage.setItem('m4_promo',promo);
post('/ad',{contentId:Number(b.getAttribute('data-id')),eventType:'CLICK',promoCode:promo}).then(function(r){
toast(r.message,r.code==='SUCCESS');
var rs=b.getAttribute('data-site'),rf=b.getAttribute('data-ref');
if(rs==='ota')window.open(siteUrl('/ota/detail.html?id='+rf),'_blank');
else window.open(siteUrl('/'+rs+'/detail.html?id='+rf+'&promo='+encodeURIComponent(promo||'')),'_blank');
});
};});
});}
$('btn-search').onclick=function(){load($('q-dest').value.trim());};
$('q-dest').onkeydown=function(e){if(e.key==='Enter')load($('q-dest').value.trim());};
$('btn-all').onclick=function(){$('q-dest').value='';load('');};
if(TA&&$('auth-panel'))TA.renderHeader();load('');loadRec();
})();
