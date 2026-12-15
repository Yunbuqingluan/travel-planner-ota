(function(){
'use strict';
var TA=window.TravelAuth;
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function req(p,o){var f=(TA&&TA.apiFetch)?TA.apiFetch:fetch;return f('/ota/api'+p,o).then(function(r){return r.json();});}
function post(p,obj){return req(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}

function loadMaterials(){
  req('/plan').then(function(j){
    var sel=$('p-material'); if(!sel)return;
    var list=j.code==='SUCCESS'?j.data:[];
    sel.innerHTML=list.length?list.map(function(m){return '<option value="'+m.id+'">'+esc(m.title)+' · '+esc(m.site)+' · '+esc(m.destination||'通用')+'</option>';}).join(''):'<option value="">暂无素材</option>';
  }).catch(function(){});
}
function loadPlans(){
  if(!TA||!TA.isLogin()){$('plan-list').innerHTML='<p class="muted">请先登录资源方账号（ota_supplier / site123456）后再查看与提交计划。</p>';return;}
  // 计划列表由平台按资源方身份返回：用统一令牌访问同源平台接口
  var f=(TA&&TA.apiFetch)?TA.apiFetch:fetch;
  f('/platform/api/audit').then(function(r){return r.json();}).then(function(j){
      var list=j.code==='SUCCESS'?j.data:[];
      if(!list.length){$('plan-list').innerHTML='<p class="muted">暂无计划</p>';return;}
      $('plan-list').innerHTML='<table class="m4-table"><tr><th>计划</th><th>目的地</th><th>预算上限/已用</th><th>素材ID</th><th>推广码</th><th>状态</th><th>审核人</th></tr>'+
        list.map(function(p){return '<tr><td>'+esc(p.title)+'</td><td>'+esc(p.destination||'-')+'</td><td class="money">¥'+esc(p.budgetLimit||p.budget||0)+' / ¥'+esc(p.budgetUsed||0)+'</td><td>'+esc(p.contentId||'-')+'</td><td><span class="promo-code">'+esc(p.promoCode||'-')+'</span></td><td><span class="status-pill status-'+esc(p.status)+'">'+esc(p.status)+'</span></td><td>'+esc(p.reviewer||'-')+'</td></tr>';}).join('')+'</table>';
    }).catch(function(){$('plan-list').innerHTML='<p class="muted">加载失败</p>';});
}
function submit(){
  if(!TA||!TA.isLogin()){toast('请先登录资源方账号',false);return;}
  var body={
    title:$('p-title').value.trim(),
    planId:Number($('p-planid').value||0),
    destination:$('p-dest').value.trim(),
    budget:Number($('p-budget').value||0),
    materialId:Number($('p-material').value||0)
  };
  if(!body.title||!body.planId){toast('请填写标题与计划编号',false);return;}
  if(body.budget<=0){toast('预算必须大于 0',false);return;}
  post('/plan',body).then(function(j){
    toast(j.message,j.code==='SUCCESS');
    if(j.code==='SUCCESS')loadPlans();
  });
}
$('btn-submit').onclick=submit;
$('btn-refresh').onclick=function(e){e.preventDefault();loadPlans();};
if(TA)TA.renderHeader();
loadMaterials();loadPlans();
})();
