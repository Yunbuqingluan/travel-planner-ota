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
    var old=sel.value;
    var list=j.code==='SUCCESS'?j.data:[];
    sel.innerHTML=list.length?list.map(function(m){return '<option value="'+m.id+'">'+esc(m.title)+' · '+esc(m.site)+' · '+esc(m.destination||'通用')+(m.supplierId?' · 我的素材':' · 公共')+'</option>';}).join(''):'<option value="">暂无素材</option>';
    if(old&&sel.querySelector('option[value="'+old+'"]'))sel.value=old;
  }).catch(function(){});
}
function createMaterial(){
  var body={title:$('m-title').value.trim(),destination:$('m-dest').value.trim(),
    landingUrl:$('m-landing').value.trim(),site:$('m-site').value,refId:0};
  if(!body.title){toast('请填写素材标题',false);return;}
  post('/material',body).then(function(j){
    toast(j.message,j.code==='SUCCESS');
    if(j.code==='SUCCESS'){$('m-title').value='';$('m-dest').value='';$('m-landing').value='';loadMaterials();}
  });
}
function loadPlans(){
  if(!TA||!TA.isLogin()){$('plan-list').innerHTML='<p class="muted">请先登录资源方账号（ota_supplier / site123456）后再查看与提交计划。</p>';return;}
  req('/plan?action=plans').then(function(j){
      var list=j.code==='SUCCESS'?j.data:[];
      if(!list.length){$('plan-list').innerHTML='<p class="muted">暂无计划</p>';return;}
      $('plan-list').innerHTML='<table class="m4-table"><tr><th>计划</th><th>目的地</th><th>预算上限/已用</th><th>投放配置</th><th>提交时间</th><th>状态</th><th>审核反馈</th><th>推广码</th><th>操作</th></tr>'+
        list.map(function(p){
          var cfg='单价¥'+esc(p.unitPrice||'0.05')+' · '+esc(p.budgetPeriod||'TOTAL')+' · '+esc(p.mediaSites||'-')+' · '+esc(p.timeWindow||'ALL')+(p.endAt?(' · 至'+esc(p.endAt).slice(0,10)):'');
          return '<tr><td>'+esc(p.title)+'</td><td>'+esc(p.destination||'-')+'</td><td class="money">¥'+esc(p.budgetLimit||p.budget||0)+' / ¥'+esc(p.budgetUsed||0)+'</td><td class="muted" style="font-size:12px">'+cfg+'</td><td class="muted">'+esc(p.submittedAt||'-')+'</td><td><span class="status-pill status-'+esc(p.status)+'">'+esc(p.status)+'</span></td><td>'+(p.rejectReason?esc(p.rejectReason):(p.reviewer?esc(p.reviewer):'-'))+'</td><td><span class="promo-code">'+esc(p.promoCode||'-')+'</span></td><td>'+(p.status==='PENDING'?('<button class="btn light small edit-plan" data-id="'+p.id+'" data-title="'+esc(p.title)+'" data-dest="'+esc(p.destination||'')+'" data-budget="'+esc(p.budgetLimit||p.budget||0)+'" data-rate="'+esc(p.commissionRate||10)+'" data-material="'+esc(p.contentId||'')+'">修改</button> <button class="btn ghost small withdraw" data-id="'+p.id+'">撤回</button>'):'-')+'</td></tr>';}).join('')+'</table>';
      document.querySelectorAll('.withdraw').forEach(function(b){b.onclick=function(){
        if(!confirm('确认撤回该计划？撤回后可修改并重新提交。'))return;
        post('/plan?action=withdraw',{id:Number(b.getAttribute('data-id'))}).then(function(r){
          toast(r.message,r.code==='SUCCESS');if(r.code==='SUCCESS')loadPlans();
        });
      };});
      document.querySelectorAll('.edit-plan').forEach(function(b){b.onclick=function(){
        var id=Number(b.getAttribute('data-id'));
        var title=prompt('计划标题',b.getAttribute('data-title'));if(title===null)return;
        var dest=prompt('目的地',b.getAttribute('data-dest'));if(dest===null)return;
        var budget=prompt('预算上限(元)',b.getAttribute('data-budget'));if(budget===null)return;
        var rate=prompt('佣金比例%',b.getAttribute('data-rate'));if(rate===null)return;
        var material=prompt('素材ID',b.getAttribute('data-material'));if(material===null)return;
        post('/plan?action=update',{id:id,title:title,destination:dest,budget:Number(budget),commissionRate:Number(rate),materialId:Number(material)}).then(function(r){
          toast(r.message,r.code==='SUCCESS');if(r.code==='SUCCESS')loadPlans();
        });
      };});
    }).catch(function(){$('plan-list').innerHTML='<p class="muted">加载失败</p>';});
}
function readConfig(){
  var sites=[];
  document.querySelectorAll('.p-site:checked').forEach(function(c){sites.push(c.value);});
  function dt(id){var v=$(id)&&$(id).value;return v?v.replace('T',' ')+':00':'';}
  return {
    unitPrice:Number($('p-price')&&$('p-price').value||0.05),
    budgetPeriod:($('p-period')&&$('p-period').value)||'TOTAL',
    mediaSites:sites.join(',')||'OTA',
    adSlot:($('p-slot')&&$('p-slot').value.trim())||'首页推荐位',
    timeWindow:($('p-window')&&$('p-window').value)||'ALL',
    startAt:dt('p-start'), endAt:dt('p-end')
  };
}
function submit(){
  if(!TA||!TA.isLogin()){toast('请先登录资源方账号',false);return;}
  var body={
    title:$('p-title').value.trim(),
    planId:Number($('p-planid').value||0),
    destination:$('p-dest').value.trim(),
    budget:Number($('p-budget').value||0),
    commissionRate:Number($('p-rate').value||10),
    materialId:Number($('p-material').value||0)
  };
  var cfg=readConfig();for(var k in cfg)body[k]=cfg[k];
  if(!body.title||!body.planId){toast('请填写标题与计划编号',false);return;}
  if(body.budget<=0){toast('预算必须大于 0',false);return;}
  post('/plan',body).then(function(j){
    toast(j.message,j.code==='SUCCESS');
    if(j.code==='SUCCESS')loadPlans();
  });
}
$('btn-submit').onclick=submit;
$('btn-refresh').onclick=function(e){e.preventDefault();loadPlans();};
if($('btn-material'))$('btn-material').onclick=createMaterial;
if(TA)TA.renderHeader();
loadMaterials();loadPlans();
})();
