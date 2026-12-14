(function(){
'use strict';
var BASE='/guide/api', SITE='guide', COVER='📖';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){return fetch(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function myOpenid(){return ($('who')&&$('who').textContent!=='未登录')?$('who').textContent:('guest-'+SITE);}
function refreshMe(){return api('/user?action=me').then(function(j){
if(j.code==='SUCCESS'){$('who').textContent=j.data.username;$('btn-logout').hidden=false;$('auth-panel').hidden=true;}
else{$('who').textContent='未登录';$('btn-logout').hidden=true;}});}
$('btn-login-toggle').onclick=function(){$('auth-panel').hidden=!$('auth-panel').hidden;};
$('auth-form').onsubmit=function(e){e.preventDefault();var f=e.target,o={};Array.prototype.forEach.call(f.elements,function(el){if(el.name)o[el.name]=el.value;});var action=o.action;delete o.action;post('/user?action='+action,o).then(function(j){toast(j.message,j.code==='SUCCESS');refreshMe();});};
$('btn-logout').onclick=function(){api('/user?action=logout').then(function(){toast('已退出',true);refreshMe();});};
function reportView(c){post('/track',{openid:myOpenid(),site:SITE,eventType:'VIEW',destination:c.destination||'',refId:c.id});}
function load(dest){
$('content-list').innerHTML='<div class="loading">加载中…</div>';
api('/contents'+(dest?'?dest='+encodeURIComponent(dest):'')).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
$('content-count').textContent=list.length;
if(!list.length){$('content-list').innerHTML='<div class="empty">暂无内容，换个目的地试试</div>';return;}
$('content-list').innerHTML=list.map(function(c){
return '<article class="card"><div class="card-cover">'+COVER+'<span class="ctag">攻略</span></div>'+
'<div class="card-body"><h3>'+esc(c.title)+'</h3><p class="summary">'+esc(c.summary||'')+'</p>'+
'<div class="card-foot"><span class="city">'+esc(c.destination||'')+'</span><button class="btn primary small detail-btn" data-id="'+c.id+'">查看详情 →</button></div></div></article>';
}).join('');
document.querySelectorAll('.detail-btn').forEach(function(b){b.onclick=function(){window.location.href='detail.html?id='+b.getAttribute('data-id');};});
});}
function loadRec(){
api('/recommend?openid='+encodeURIComponent(myOpenid())).then(function(j){
var list=j.code==='SUCCESS'?j.data:[];
if(!$('rec-list'))return;
$('rec-list').innerHTML=list.length?list.slice(0,6).map(function(r){
var tag=r.site==='ota'?'OTA':(r.site==='guide'?'攻略':'Vlog');
return '<article class="card"><div class="card-cover" style="background:linear-gradient(135deg,#FF8F00,#FFB74D)">✨<span class="ctag">推荐</span></div>'+
'<div class="card-body"><h3>'+esc(r.title)+'</h3><p class="summary"><span class="tag">'+tag+'</span> '+esc(r.destination||'')+'</p>'+
'<div class="card-foot"><span class="muted">跨平台推荐</span><button class="btn primary small rec-click" data-id="'+r.id+'" data-site="'+esc(r.site)+'" data-ref="'+r.refId+'">查看并计费</button></div></div></article>';
}).join(''):'<div class="empty">暂无推荐</div>';
document.querySelectorAll('.rec-click').forEach(function(b){b.onclick=function(){
post('/ad',{openid:myOpenid(),contentId:Number(b.getAttribute('data-id')),eventType:'CLICK'}).then(function(r){
toast(r.message,r.code==='SUCCESS');
var rs=b.getAttribute('data-site'),rf=b.getAttribute('data-ref');
if(rs==='ota')window.open('http://localhost:8080/ota/detail.html?id='+rf,'_blank');
else window.open('http://localhost:8080/'+rs+'/detail.html?id='+rf,'_blank');
});
};});
});}
$('btn-search').onclick=function(){load($('q-dest').value.trim());};
$('q-dest').onkeydown=function(e){if(e.key==='Enter')load($('q-dest').value.trim());};
$('btn-all').onclick=function(){$('q-dest').value='';load('');};
refreshMe();load('');loadRec();
})();
