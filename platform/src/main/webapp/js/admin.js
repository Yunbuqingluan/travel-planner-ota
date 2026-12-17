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
  $('plan-list').innerHTML='<table class="m4-table"><tr><th><input type="checkbox" id="plan-all"></th><th>计划</th><th>资源方</th><th>目的地</th><th>预算上限/已用</th><th>状态</th><th>审核信息</th><th>操作</th></tr>'+
   list.map(function(a){
    var op=a.status==='PENDING'?('<button class="btn primary small approve" data-id="'+a.id+'">通过</button> <button class="btn danger small reject" data-id="'+a.id+'">拒绝</button>'):'<span class="muted">'+esc(a.reviewedAt||'-')+'</span>';
    var info=a.rejectReason?('驳回：'+esc(a.rejectReason)):esc(a.reviewer||'-');
    return '<tr><td>'+(a.status==='PENDING'?'<input type="checkbox" class="plan-id" value="'+a.id+'">':'')+'</td><td>'+esc(a.title)+'</td><td>'+esc(a.supplier||'资源方'+a.supplierId)+'</td><td>'+esc(a.destination||'-')+'</td><td class="money">¥'+esc(a.budgetLimit||a.budget||0)+' / ¥'+esc(a.budgetUsed||0)+'</td><td><span class="status-pill status-'+esc(a.status)+'">'+esc(a.status)+'</span></td><td>'+info+'</td><td>'+op+'</td></tr>';
   }).join('')+'</table>';
  var all=$('plan-all');if(all)all.onclick=function(){document.querySelectorAll('.plan-id').forEach(function(c){c.checked=all.checked;});};
  document.querySelectorAll('.approve').forEach(function(b){b.onclick=function(){review(b.getAttribute('data-id'),'APPROVED');};});
  document.querySelectorAll('.reject').forEach(function(b){b.onclick=function(){review(b.getAttribute('data-id'),'REJECTED');};});
});}
// P2 批量审核
function reviewBatch(decision){
  var ids=[];document.querySelectorAll('.plan-id:checked').forEach(function(c){ids.push(c.value);});
  if(!ids.length){Portal.toast('请先勾选待审计划',false);return;}
  var reason='';
  if(decision==='REJECTED'){reason=prompt('批量驳回原因（资源方可见）','');if(reason===null)return;if(!reason.trim()){Portal.toast('批量驳回必须填写原因',false);return;}}
  post('/audit?action=reviewBatch',{ids:ids,decision:decision,reason:reason}).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');loadPlans();loadCampaigns();loadReportBrief();});
}
function review(id,decision){
  var reason='';
  if(decision==='REJECTED'){reason=prompt('请填写驳回原因（资源方可见）','');if(reason===null)return;if(!reason.trim()){Portal.toast('驳回必须填写原因',false);return;}}
  post('/audit?action=review',{id:Number(id),decision:decision,reason:reason}).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');loadPlans();loadCampaigns();loadReportBrief();});
}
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
      // P1 行为溯源：展示形成该画像的行为日志
      api('/profile?action=behaviors&openid='+encodeURIComponent(oid)).then(function(bj){
        var bl=bj.code==='SUCCESS'?bj.data:[];
        var trace=bl.length?('<table class="m4-table" style="margin-top:8px"><tr><th>站点</th><th>行为</th><th>目的地</th><th>内容ID</th><th>时间</th></tr>'+
          bl.slice(0,10).map(function(b){return '<tr><td>'+esc(b.site||'-')+'</td><td>'+esc(b.eventType)+'</td><td>'+esc(b.destination||'-')+'</td><td>'+esc(b.refId||'-')+'</td><td>'+esc(String(b.createdAt||'').replace('T',' ').slice(0,19))+'</td></tr>';}).join('')+'</table>'):'<p class="muted" style="margin-top:8px">暂无行为记录</p>';
        $('profile-result').innerHTML='<div class="profile-box">'+left+'<div>'+right+'<div style="margin-top:14px"><strong>行为溯源</strong>'+trace+'</div></div></div>';
      });
    });
  });
}
function loadMembers(){api('/auth?action=accounts').then(function(j){
  var list=j.code==='SUCCESS'?j.data:[];
  if(!list.length){$('member-list').innerHTML='<p class="muted">暂无会员</p>';return;}
  $('member-list').innerHTML='<table class="m4-table"><tr><th>用户名</th><th>角色</th><th>会员ID</th><th>显示名</th><th>范围</th><th>画像目的地</th><th>状态</th><th>操作</th></tr>'+
    list.map(function(m){
      var dis="DISABLED"===String(m.status).toUpperCase();
      var op='<button class="btn ghost small edit-acct" data-u="'+esc(m.username)+'" data-n="'+esc(m.displayName||'')+'">改名</button> '+
             '<button class="btn light small edit-profile" data-u="'+esc(m.username)+'" data-r="'+esc(m.role)+'" data-scope="'+esc(m.siteScope||'')+'" data-mid="'+(m.memberId||'')+'">档案</button> '+
             '<button class="btn '+(dis?'primary':'danger')+' small toggle-acct" data-u="'+esc(m.username)+'" data-s="'+(dis?'ACTIVE':'DISABLED')+'">'+(dis?'启用':'停用')+'</button>';
      return '<tr><td>'+esc(m.username)+'</td><td>'+esc(m.role)+'</td><td>'+(m.memberId?esc(m.memberId):'<span class="muted">未绑定</span>')+'</td><td>'+esc(m.displayName||'-')+'</td><td>'+esc(m.siteScope||'-')+'</td><td>'+esc(m.topDestination||'-')+'</td><td><span class="status-pill status-'+(dis?'REJECTED':'APPROVED')+'">'+esc(m.status||'ACTIVE')+'</span></td><td>'+op+'</td></tr>';
    }).join('')+'</table>';
  document.querySelectorAll('.edit-acct').forEach(function(b){b.onclick=function(){
    var name=prompt('请输入新的显示名',b.getAttribute('data-n'));
    if(name===null)return;
    post('/auth?action=accountUpdate',{username:b.getAttribute('data-u'),displayName:name}).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');loadMembers();});
  };});
  // P1 会员档案：维护角色 / 站点范围 / member_id 绑定
  document.querySelectorAll('.edit-profile').forEach(function(b){b.onclick=function(){
    var u=b.getAttribute('data-u');
    var role=prompt('角色（TOURIST/SUPPLIER/ADMIN/SITE_ADMIN/SITE_SUPPLIER/WEBMASTER）',b.getAttribute('data-r'));
    if(role===null)return;
    var scope=prompt('站点范围（ALL/PLATFORM/OTA/GUIDE/VLOG）',b.getAttribute('data-scope')||'ALL');
    if(scope===null)return;
    var mid=prompt('绑定会员ID（member.id，留空则不改）',b.getAttribute('data-mid'));
    if(mid===null)return;
    post('/auth?action=profileUpdate',{username:u,role:role,siteScope:scope,memberId:mid}).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');if(j.code==='SUCCESS')loadMembers();});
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
var commPage=1;
function commQuery(){
  var q='?page='+commPage+'&size=10'+
    '&planId='+encodeURIComponent($('cf-plan').value.trim())+
    '&productId='+encodeURIComponent($('cf-product').value.trim())+
    '&status='+encodeURIComponent($('cf-status').value)+
    '&days='+encodeURIComponent($('cf-days').value);
  api('/commission'+q).then(function(j){
    if(j.code!=='SUCCESS'){$('commission-list').innerHTML='<p class="muted">'+esc(j.message)+'</p>';return;}
    var d=j.data,list=d.list||[];
    $('commission-list').innerHTML=list.length?('<table class="m4-table"><tr><th><input type="checkbox" id="cf-all"></th><th>订单</th><th>计划/产品</th><th>结算金额</th><th>状态</th><th>凭证</th></tr>'+
      list.map(function(c){return '<tr><td>'+(c.settleStatus==='PENDING'?'<input type="checkbox" class="cf-id" value="'+c.id+'">':'')+'</td><td>'+esc(c.orderNo||'-')+' · '+esc(c.openid||'')+(c.promoCode?' · <span class="promo-code">'+esc(c.promoCode)+'</span>':'')+'</td><td>计划#'+esc(c.planId||'-')+' / 产品#'+esc(c.productId||'-')+'</td><td>¥'+esc(c.baseAmount)+' × '+esc(c.rate)+'% = <strong class="money">¥'+esc(c.amount)+'</strong></td><td><span class="status-pill status-'+(c.settleStatus==='SETTLED'?'APPROVED':'PENDING')+'">'+esc(c.settleStatus==='SETTLED'?'已结':'待结')+'</span></td><td>'+esc(c.voucherNo||'-')+'</td></tr>';}).join('')+'</table>'):'<p class="muted">暂无符合条件的佣金记录</p>';
    $('cf-page').textContent='第 '+d.page+' 页 · 共 '+d.total+' 笔';
    var all=$('cf-all');if(all)all.onclick=function(){document.querySelectorAll('.cf-id').forEach(function(x){x.checked=all.checked;});};
  });
}
function loadCommissions(){commPage=1;commQuery();}
function settleCommissions(){
  var ids=[];document.querySelectorAll('.cf-id:checked').forEach(function(x){ids.push(x.value);});
  if(!ids.length){Portal.toast('请先勾选待结佣金',false);return;}
  post('/commission?action=settle',{ids:ids.join(','),voucherPrefix:'VCH'}).then(function(j){
    Portal.toast(j.message,j.code==='SUCCESS');if(j.code==='SUCCESS')commQuery();
  });
}
// P2：产品管理——OTA 产品库由营销方负责，跨站同源调用 OTA 网关
function otaFetch(path,opt){
  opt=opt||{};var h=new Headers(opt.headers||{});
  try{var a=JSON.parse(localStorage.getItem('travel_auth')||'null');if(a&&a.token)h.set('Authorization','Bearer '+a.token);}catch(e){}
  opt.headers=h;return fetch('/ota/api'+path,opt).then(function(r){return r.json();});
}
function otaPost(path,obj){return otaFetch(path,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function loadProducts(){
  otaFetch('/products?action=manage').then(function(j){
    var list=j.code==='SUCCESS'?j.data:[];
    $('product-list').innerHTML=list.length?('<table class="m4-table"><tr><th>ID</th><th>产品</th><th>类型</th><th>城市</th><th>价格</th><th>库存</th><th>状态</th><th>操作</th></tr>'+
      list.slice(0,30).map(function(p){return '<tr><td>'+p.id+'</td><td>'+esc(p.title)+'</td><td>'+esc(p.type)+'</td><td>'+esc(p.city||'-')+'</td><td class="money">¥'+esc(p.price)+'</td><td>'+esc(p.stock)+'</td><td>'+esc(p.status)+'</td><td><button class="btn light small pd-edit" data-id="'+p.id+'" data-price="'+esc(p.price)+'" data-stock="'+esc(p.stock)+'" data-status="'+esc(p.status)+'">改价/库存</button> <button class="btn ghost small pd-toggle" data-id="'+p.id+'" data-s="'+(p.status==='ON'?'OFF':'ON')+'">'+(p.status==='ON'?'下架':'上架')+'</button></td></tr>';}).join('')+'</table>'):'<p class="muted">暂无产品</p>';
    document.querySelectorAll('.pd-toggle').forEach(function(b){b.onclick=function(){otaPost('/products',{action:'update',id:Number(b.getAttribute('data-id')),status:b.getAttribute('data-s')}).then(function(r){Portal.toast(r.message,r.code==='SUCCESS');loadProducts();});};});
    document.querySelectorAll('.pd-edit').forEach(function(b){b.onclick=function(){
      var id=Number(b.getAttribute('data-id'));
      var price=prompt('新价格',b.getAttribute('data-price'));if(price===null)return;
      var stock=prompt('新库存',b.getAttribute('data-stock'));if(stock===null)return;
      otaPost('/products',{action:'update',id:id,price:price,stock:stock}).then(function(r){Portal.toast(r.message,r.code==='SUCCESS');loadProducts();});
    };});
  });
}
function createProduct(){
  var body={action:'create',title:$('pd-title').value.trim(),type:$('pd-type').value.trim(),city:$('pd-city').value.trim(),price:$('pd-price').value,stock:$('pd-stock').value};
  if(!body.title||!body.type||!body.price){Portal.toast('请填写标题、类型与价格',false);return;}
  otaPost('/products',body).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');if(j.code==='SUCCESS')loadProducts();});
}
Portal.init({page:'admin',roles:['ADMIN'],gateTitle:'需要营销方权限',
  gateDesc:'营销后台包含全站审核、会员与佣金明细，仅营销方管理员可见。',
  onReady:function(me){
    $('gate').hidden=true; $('admin-body').hidden=false;
    $('btn-refresh-stats').onclick=function(e){e.preventDefault();loadStats();};
    $('btn-plan-batch-approve').onclick=function(){reviewBatch('APPROVED');};
    $('btn-plan-batch-reject').onclick=function(){reviewBatch('REJECTED');};
    $('btn-pd-create').onclick=createProduct;
    $('btn-refresh-comm').onclick=function(e){e.preventDefault();loadCommissions();};
    $('btn-comm-query').onclick=function(){commPage=1;commQuery();};
    $('btn-comm-settle').onclick=settleCommissions;
    $('cf-prev').onclick=function(){if(commPage>1){commPage--;commQuery();}};
    $('cf-next').onclick=function(){commPage++;commQuery();};
    $('btn-profile').onclick=loadProfile;
    $('btn-profile-save').onclick=saveProfile;
    $('btn-account-create').onclick=createAccount;
    loadStats();loadPlans();loadCampaigns();loadReportBrief();loadProfile();loadMembers();loadProducts();loadCommissions();
  }
});
})();
