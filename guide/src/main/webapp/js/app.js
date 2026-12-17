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
function myOpenid(){return uid()||(window.anonVisitId?window.anonVisitId():'guest-'+'guide');}
function reportView(c){post('/track',{openid:myOpenid(),anonId:(TA&&TA.openid())?'':myOpenid(),site:SITE,eventType:'VIEW',destination:c.destination||'',refId:c.id});}

var focusDest='',recDest='',allContent=[];
function lastSearch(){try{return localStorage.getItem('travel_last_search_dest')||'';}catch(e){return '';}}
function limitOf(){var el=$('content-list');return el?parseInt(el.getAttribute('data-limit')||'0',10):0;}
function renderContent(list,limit,focus){
// 首页按最近关注目的地优先；二级页用户手动筛选时不重排
var view=focus?list.slice().sort(function(a,b){return (b.destination===focus)-(a.destination===focus);}):list.slice();
if(limit>0)view=view.slice(0,limit);
$('content-list').innerHTML=view.length?view.map(function(c){
return '<article class="card"><div class="card-cover">'+window.coverHtml(c.coverUrl,COVER)+'<span class="ctag">攻略</span></div>'+
'<div class="card-body"><h3>'+esc(c.title)+'</h3><p class="summary">'+esc(c.summary||'')+'</p>'+
'<div class="card-foot"><span class="city">'+esc(c.destination||'')+'</span><button class="btn primary small detail-btn" data-id="'+c.id+'">查看详情 →</button><button class="btn ghost small fav-btn" data-id="'+c.id+'">☆ 收藏</button></div></div></article>';
}).join(''):'<div class="empty">暂无内容，换个目的地试试</div>';
document.querySelectorAll('#content-list .detail-btn').forEach(function(b){b.onclick=function(){window.location.href='detail.html?id='+b.getAttribute('data-id');};});
if(window.Engagement)document.querySelectorAll('#content-list .fav-btn').forEach(function(b){b.onclick=function(){Engagement.toggle(Number(b.getAttribute('data-id')));};});
}
function load(dest){
$('content-list').innerHTML='<div class="loading">加载中…</div>';
api('/contents'+(dest?'?dest='+encodeURIComponent(dest):'')).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
allContent=list;
if($('content-count'))$('content-count').textContent=list.length;
renderContent(list,limitOf(),dest?'':focusDest);
});}
function loadRec(){
api('/recommend?anonId='+encodeURIComponent(window.anonVisitId?window.anonVisitId():'')).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
recDest=list.length?(list[0].destination||''):'';
focusDest=lastSearch()||recDest;
var reason=$('rec-reason');
if(reason)reason.textContent=focusDest?('其他网站精选 · 因你最近关注 '+focusDest):'其他网站精选 · 跨站行为画像';
var tip=$('focus-tip');if(tip)tip.textContent=focusDest?('· 优先展示 '+focusDest+' 相关'):'';
if($('rec-list')){
$('rec-list').innerHTML=list.length?list.slice(0,4).map(function(r){
var tag=r.site==='ota'?'OTA':(r.site==='guide'?'攻略':'Vlog');
return '<article class="rec-card" data-rid="'+r.id+'" data-rpromo="'+esc(r.promoCode||'')+'"><div class="card-cover" style="background:linear-gradient(135deg,#FF8F00,#FFB74D)">✨<span class="ctag">推荐</span></div>'+
'<div class="card-body"><h3>'+esc(r.title)+'</h3><p class="summary"><span class="tag">'+tag+'</span> '+esc(r.destination||'')+'</p>'+
'<div class="card-foot"><span class="muted">跨平台推荐</span><button class="btn primary small rec-click" data-id="'+r.id+'" data-site="'+esc(r.site)+'" data-ref="'+r.refId+'" data-promo="'+esc(r.promoCode||'')+'">查看详情</button></div></div></article>';
}).join(''):'<div class="empty">暂无推荐</div>';
reportImpressions();
}function reportImpressions(){
if(typeof IntersectionObserver==='undefined')return;
var io=new IntersectionObserver(function(entries){
entries.forEach(function(e){
if(e.isIntersecting&&!e.target.getAttribute('data-imp-sent')){
e.target.setAttribute('data-imp-sent','1');
var card=e.target,rid=Number(card.getAttribute('data-rid')),promo=card.getAttribute('data-rpromo')||'';
post('/ad',{contentId:rid,eventType:'IMPRESSION',promoCode:promo,anonId:(window.anonVisitId?window.anonVisitId():'')});
io.unobserve(card);
}
});
},{threshold:0.4});
document.querySelectorAll('.rec-card').forEach(function(c){io.observe(c);});
}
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
renderContent(allContent,limitOf(),focusDest);
});}
function syncAllLink(dest){var a=$('all-link');if(a)a.href='all.html'+(dest?'?dest='+encodeURIComponent(dest):'');}
function reportSearch(dest){if(dest)localStorage.setItem('travel_last_search_dest',dest);return post('/track',{site:SITE,eventType:'SEARCH',destination:dest||'',refId:0,anonId:window.anonVisitId?window.anonVisitId():''}).catch(function(){return null;});}
function doSearch(){var dest=$('q-dest')?$('q-dest').value.trim():'';if(dest)focusDest=dest;syncAllLink(dest);load(dest);reportSearch(dest).then(function(){loadRec();});}
if($('btn-search'))$('btn-search').onclick=function(){doSearch();};
if($('q-dest'))$('q-dest').onkeydown=function(e){if(e.key==='Enter')doSearch();};
if($('btn-all'))$('btn-all').onclick=function(){$('q-dest').value='';doSearch();};
try{var q=new URLSearchParams(location.search);if($('q-dest')&&q.get('dest'))$('q-dest').value=q.get('dest');}catch(e){}
var initDest=($('q-dest')?$('q-dest').value.trim():'');if(initDest)focusDest=initDest;syncAllLink(initDest);
if(TA)TA.renderHeader();load(initDest);loadRec();
})();
