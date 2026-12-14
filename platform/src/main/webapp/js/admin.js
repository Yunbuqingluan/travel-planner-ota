(function(){
'use strict';
var BASE='/platform/api';
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){return fetch(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}

// 权限门禁：未登录或非管理员，显示锁定页
api('/auth?action=isAdmin').then(function(j){
  if(j.code!=='SUCCESS'||j.data!==true){
    $('gate').innerHTML='<div class="icon">🔒</div><h2 style="color:#C62828">需要管理员权限</h2>'+
      '<p class="muted" style="margin:12px 0">后台数据仅管理员可见，请先使用管理员账号登录。</p>'+
      '<p class="muted">演示账号：admin / admin123</p>'+
      '<p style="margin-top:20px"><a href="index.html" class="btn primary">返回前台登录</a></p>';
    return;
  }
  api('/auth?action=me').then(function(me){
    $('who').textContent=me.data.username||'管理员';
    $('btn-logout').hidden=false;
  });
  $('gate').hidden=true;
  $('admin-body').hidden=false;
  loadAll();
});

$('btn-logout').onclick=function(){api('/auth?action=logout').then(function(){location.href='index.html';});};

function loadStats(){api('/ad').then(function(j){
  if(j.code!=='SUCCESS'){return;}
  var d=j.data;
  var items=[['行为上报',d.behaviors],['用户画像',d.profiles],['已计费事件',d.billed],['广告收入 ¥',d.adRevenue],['佣金总额 ¥',d.commissionTotal],['推荐素材',d.recommends]];
  $('stats').innerHTML=items.map(function(x){return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';}).join('');
});}
function loadProfile(){var oid=$('profile-openid').value.trim();
  api('/profile?openid='+encodeURIComponent(oid)).then(function(pj){
    if(pj.code!=='SUCCESS'){$('profile-result').innerHTML='<p class="muted">'+esc(pj.message)+'</p>';return;}
    var p=pj.data;
    var left=p?'<div class="profile-id"><h3>'+esc(p.openid)+'</h3><p>常去目的地：<strong>'+esc(p.topDestination||'未形成')+'</strong></p><p>累计行为：<strong>'+p.behaviorCount+'</strong> 次</p><p class="muted">'+esc(p.updatedAt||'')+'</p></div>':'<div class="profile-id"><h3>'+esc(oid)+'</h3><p class="muted">暂无画像</p></div>';
    api('/profile?action=recommend&openid='+encodeURIComponent(oid)).then(function(rec){
      var list=rec.code==='SUCCESS'?rec.data:[];
      var right=list.length?list.map(function(r){return '<div class="rec-item"><span>'+esc(r.title)+'</span><span><span class="rec-site '+esc(r.site)+'">'+esc(r.site)+'</span> '+esc(r.destination||'')+'</span></div>';}).join(''):'<p class="muted">暂无推荐</p>';
      $('profile-result').innerHTML='<div class="profile-box">'+left+'<div>'+right+'</div></div>';
    });
  });
}
function loadAudits(){api('/audit').then(function(j){
  var list=j.code==='SUCCESS'?j.data:[];
  if(!list.length){$('audit-list').innerHTML='<p class="muted">暂无审核记录</p>';return;}
  $('audit-list').innerHTML=list.map(function(a){
    var op=a.status==='PENDING'?'<span><button class="btn primary small approve" data-id="'+a.id+'">通过</button> <button class="btn danger small reject" data-id="'+a.id+'">拒绝</button></span>':'<span class="muted">审核人 '+esc(a.reviewer||'-')+'</span>';
    return '<div class="order-row"><span>'+esc(a.title)+'</span><span class="status-pill status-'+esc(a.status)+'">'+esc(a.status)+'</span>'+op+'</div>';
  }).join('');
  document.querySelectorAll('.approve').forEach(function(b){b.onclick=function(){review(b.getAttribute('data-id'),'APPROVED');};});
  document.querySelectorAll('.reject').forEach(function(b){b.onclick=function(){review(b.getAttribute('data-id'),'REJECTED');};});
});}
function review(id,decision){post('/audit?action=review',{id:Number(id),decision:decision}).then(function(j){toast(j.message,j.code==='SUCCESS');loadAudits();});}
function loadMembers(){api('/auth?action=members').then(function(j){
  var list=j.code==='SUCCESS'?j.data:[];
  $('member-list').innerHTML=list.map(function(m){return '<div class="order-row"><span>'+esc(m.username)+'</span><span class="muted">'+esc(m.role)+' · '+esc(m.status)+'</span></div>';}).join('');
});}
function loadCommissions(){api('/commission').then(function(j){
  var list=j.code==='SUCCESS'?j.data:[];
  $('commission-list').innerHTML=list.length?list.map(function(c){return '<div class="order-row"><span>'+esc(c.orderNo||'-')+' · '+esc(c.openid||'')+'</span><span>基数 ¥'+esc(c.baseAmount)+' × '+esc(c.rate)+'% = <strong style="color:var(--primary)">¥'+esc(c.amount)+'</strong></span></div>';}).join(''):'<p class="muted">暂无佣金，去 OTA 预订后自动结算</p>';
});}
function loadAll(){loadStats();loadProfile();loadAudits();loadMembers();loadCommissions();}
$('btn-refresh-stats').onclick=function(e){e.preventDefault();loadStats();};
$('btn-refresh-comm').onclick=function(e){e.preventDefault();loadCommissions();};
$('btn-profile').onclick=loadProfile;
})();
