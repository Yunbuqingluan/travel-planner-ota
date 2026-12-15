(function(){
'use strict';
var $=function(id){return document.getElementById(id);};
var esc=Portal.esc, api=Portal.api, post=Portal.post;
function loadStats(){api('/ad').then(function(j){
  if(j.code!=='SUCCESS')return;
  var d=j.data;
  var items=[['行为上报',d.behaviors],['用户画像',d.profiles],['已计费事件',d.billed],['广告收入 ¥',d.adRevenue],['佣金总额 ¥',d.commissionTotal],['推荐素材',d.recommends]];
  $('stats').innerHTML=items.map(function(x){return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';}).join('');
});}
function loadPlans(){api('/audit').then(function(j){
  var list=j.code==='SUCCESS'?j.data:[];
  if(!list.length){$('plan-list').innerHTML='<p class="muted">暂无分销计划</p>';return;}
  $('plan-list').innerHTML='<table class="m4-table"><tr><th>计划</th><th>资源方</th><th>目的地</th><th>推广码</th><th>状态</th><th>操作</th></tr>'.replace('<th>状态</th>','<th>状态</th>')+
   list.map(function(a){
    var op=a.status==='PENDING'?('<button class="btn primary small approve" data-id="'+a.id+'">通过</button> <button class="btn danger small reject" data-id="'+a.id+'">拒绝</button>'):'<span class="muted">'+esc(a.reviewer||'-')+'</span>';
    return '<tr><td>'+esc(a.title)+'</td><td>'+esc(a.supplier||'资源方'+a.supplierId)+'</td><td>'+esc(a.destination||'-')+'</td><td>'+(a.promoCode?'<span class="promo-code">'+esc(a.promoCode)+'</span>':'-')+'</td><td><span class="status-pill status-'+esc(a.status)+'">'+esc(a.status)+'</span></td><td>'+op+'</td></tr>';
   }).join('')+'</table>';
  document.querySelectorAll('.approve').forEach(function(b){b.onclick=function(){review(b.getAttribute('data-id'),'APPROVED');};});
  document.querySelectorAll('.reject').forEach(function(b){b.onclick=function(){review(b.getAttribute('data-id'),'REJECTED');};});
});}
function review(id,decision){post('/audit?action=review',{id:Number(id),decision:decision}).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');loadPlans();loadCampaigns();loadReportBrief();});}
function loadCampaigns(){api('/campaign').then(function(j){
  var list=j.code==='SUCCESS'?j.data:[];
  $('admin-campaign-list').innerHTML=list.length?('<table class="m4-table"><tr><th>推广码</th><th>资源方</th><th>投放站点</th><th>广告位</th><th>状态</th></tr>'+
    list.map(function(c){return '<tr><td><span class="promo-code">'+esc(c.promoCode)+'</span></td><td>'+esc(c.supplier||'-')+'</td><td>'+esc(c.site)+'</td><td>'+esc(c.slot)+'</td><td>'+esc(c.status)+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无投放活动，审核通过计划后自动生成</p>';
});}
function loadReportBrief(){api('/report?group=summary').then(function(j){
  if(j.code!=='SUCCESS')return;
  var d=j.data;
  $('report-brief').innerHTML='<div class="stat-grid">'+
   [['分销计划',d.plans],['已通过',d.approved],['投放活动',d.campaigns],['投放事件',d.events],['已归因事件',d.attributed],['归因佣金 ¥',d.attributedCommission]].map(function(x){
    return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';
   }).join('')+'</div>';
});}
function loadProfile(){var oid=$('profile-openid').value.trim();
  api('/profile?openid='+encodeURIComponent(oid)).then(function(pj){
    if(pj.code!=='SUCCESS'){$('profile-result').innerHTML='<p class="muted">'+esc(pj.message)+'</p>';return;}
    var p=pj.data;
    var left=p?'<div class="profile-id"><h3>'+esc(p.openid)+'</h3><p>常去目的地：<strong>'+esc(p.topDestination||'未形成')+'</strong></p><p>累计行为：<strong>'+p.behaviorCount+'</strong> 次</p><p class="muted">'+esc(p.updatedAt||'')+'</p></div>':'<div class="profile-id"><h3>'+esc(oid)+'</h3><p class="muted">暂无画像</p></div>';
    api('/profile?action=recommend&openid='+encodeURIComponent(oid)).then(function(rec){
      var list=rec.code==='SUCCESS'?rec.data:[];
      var right=list.length?list.map(function(r){return '<div class="rec-item"><span>'+esc(r.title)+'</span><span><span class="rec-site '+esc(r.site)+'">'+esc(r.site)+'</span> '+esc(r.destination||'')+(r.promoCode?' · <span class="promo-code">'+esc(r.promoCode)+'</span>':'')+'</span></div>';}).join(''):'<p class="muted">暂无推荐</p>';
      $('profile-result').innerHTML='<div class="profile-box">'+left+'<div>'+right+'</div></div>';
    });
  });
}
function loadMembers(){api('/auth?action=accounts').then(function(j){
  var list=j.code==='SUCCESS'?j.data:[];
  if(!list.length){$('member-list').innerHTML='<p class="muted">暂无会员</p>';return;}
  $('member-list').innerHTML='<table class="m4-table"><tr><th>用户名</th><th>角色</th><th>显示名</th><th>范围</th><th>画像目的地</th><th>状态</th><th>操作</th></tr>'+
    list.map(function(m){
      var dis="DISABLED"===String(m.status).toUpperCase();
      var op='<button class="btn ghost small edit-acct" data-u="'+esc(m.username)+'" data-n="'+esc(m.displayName||'')+'">改名</button> '+
             '<button class="btn '+(dis?'primary':'danger')+' small toggle-acct" data-u="'+esc(m.username)+'" data-s="'+(dis?'ACTIVE':'DISABLED')+'">'+(dis?'启用':'停用')+'</button>';
      return '<tr><td>'+esc(m.username)+'</td><td>'+esc(m.role)+'</td><td>'+esc(m.displayName||'-')+'</td><td>'+esc(m.siteScope||'-')+'</td><td>'+esc(m.topDestination||'-')+'</td><td><span class="status-pill status-'+(dis?'REJECTED':'APPROVED')+'">'+esc(m.status||'ACTIVE')+'</span></td><td>'+op+'</td></tr>';
    }).join('')+'</table>';
  document.querySelectorAll('.edit-acct').forEach(function(b){b.onclick=function(){
    var name=prompt('请输入新的显示名',b.getAttribute('data-n'));
    if(name===null)return;
    post('/auth?action=accountUpdate',{username:b.getAttribute('data-u'),displayName:name}).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');loadMembers();});
  };});
  document.querySelectorAll('.toggle-acct').forEach(function(b){b.onclick=function(){
    var s=b.getAttribute('data-s');
    if(s==='DISABLED'&&!confirm('确认停用账号 '+b.getAttribute('data-u')+'？停用后其令牌立即失效。'))return;
    post('/auth?action=accountUpdate',{username:b.getAttribute('data-u'),status:s}).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');loadMembers();});
  };});
});}
function saveProfile(){
  var body={openid:$('pm-openid').value.trim(),topDestination:$('pm-dest').value.trim(),
    behaviorCount:Number($('pm-count').value||0),remark:$('pm-remark').value.trim()};
  if(!body.openid){Portal.toast('请填写 openid',false);return;}
  api('/profile',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(body)}).then(function(j){
    Portal.toast(j.message,j.code==='SUCCESS');
    if(j.code==='SUCCESS'){$('profile-openid').value=body.openid;loadProfile();loadMembers();}
  });
}
function createAccount(){
  var body={username:$('ac-user').value.trim(),password:$('ac-pass').value,role:$('ac-role').value,displayName:$('ac-name').value.trim()};
  if(!body.username||!body.password){Portal.toast('请填写用户名与密码',false);return;}
  post('/auth?action=accountCreate',body).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');if(j.code==='SUCCESS')loadMembers();});
}
function loadCommissions(){api('/commission').then(function(j){
  var list=j.code==='SUCCESS'?j.data:[];
  $('commission-list').innerHTML=list.length?list.map(function(c){return '<div class="order-row"><span>'+esc(c.orderNo||'-')+' · '+esc(c.openid||'')+(c.promoCode?' · <span class="promo-code">'+esc(c.promoCode)+'</span>':'')+'</span><span>¥'+esc(c.baseAmount)+' × '+esc(c.rate)+'% = <strong class="money">¥'+esc(c.amount)+'</strong></span></div>';}).join(''):'<p class="muted">暂无佣金，去 OTA 预订后自动结算</p>';
});}
Portal.init({page:'admin',roles:['ADMIN'],gateTitle:'需要营销方权限',
  gateDesc:'营销后台包含全站审核、会员与佣金明细，仅营销方管理员可见。',
  onReady:function(me){
    $('gate').hidden=true; $('admin-body').hidden=false;
    $('btn-refresh-stats').onclick=function(e){e.preventDefault();loadStats();};
    $('btn-refresh-comm').onclick=function(e){e.preventDefault();loadCommissions();};
    $('btn-profile').onclick=loadProfile;
    $('btn-profile-save').onclick=saveProfile;
    $('btn-account-create').onclick=createAccount;
    loadStats();loadPlans();loadCampaigns();loadReportBrief();loadProfile();loadMembers();loadCommissions();
  }
});
})();
