(function(){
'use strict';
var $=function(id){return document.getElementById(id);};
var esc=Portal.esc, api=Portal.api, post=Portal.post;
function stat(items){return items.map(function(x){return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';}).join('');}
function status(s){return '<span class="status-pill status-'+esc(s)+'">'+esc(s)+'</span>';}
function dt(id){var el=$(id),v=el&&el.value;return v?(v.replace('T',' ')+':00').slice(0,19):'';}

/* ---- 分段按钮（替代下拉框）：读取当前选中值 ---- */
function segVal(groupId){var el=document.querySelector('#'+groupId+' .seg.active');return el?el.getAttribute('data-val'):'';}
function bindSeg(groupId){
  var box=$(groupId); if(!box)return;
  box.querySelectorAll('.seg').forEach(function(b){b.onclick=function(){
    box.querySelectorAll('.seg').forEach(function(x){x.classList.remove('active');});
    b.classList.add('active');
  };});
}

/* ---- 推广素材：卡片点选（替代下拉框）---- */
var materials=[], selectedMaterialId=0;
function selectMaterial(id){
  selectedMaterialId=String(id||'');
  var hidden=$('p-material-id'); if(hidden)hidden.value=selectedMaterialId;
  var cards=document.querySelectorAll('#material-list .material-card');
  cards.forEach(function(c){c.classList.toggle('selected',c.getAttribute('data-id')===selectedMaterialId);});
}
function renderMaterials(list, preferId){
  materials=list||[];
  var box=$('material-list'); if(!box)return;
  if(!materials.length){box.innerHTML='<p class="muted">暂无可选素材，点上方「＋ 新建我的素材」创建第一条。</p>';return;}
  var cur=String(preferId||'')||String(selectedMaterialId||'')||String(materials[0].id);
  if(!materials.some(function(m){return String(m.id)===cur;}))cur=String(materials[0].id);
  box.innerHTML='<div class="material-grid">'+materials.map(function(m){
    var on=String(m.id)===cur;
    return '<div class="material-card'+(on?' selected':'')+'" data-id="'+m.id+'" role="button" tabindex="0">'+
      '<div class="mc-top"><span class="mc-badge '+(m.supplierId?'own':'public')+'">'+(m.supplierId?'自建':'公共')+'</span>'+
      '<span class="mc-site">'+esc(m.site||'-')+'</span></div>'+
      '<div class="mc-name">'+esc(m.title)+'</div>'+
      '<div class="mc-meta">'+esc(m.destination||'不限目的地')+(m.landingUrl?(' · '+esc(m.landingUrl)):'')+'</div>'+
      '</div>';
  }).join('')+'</div>';
  selectMaterial(cur);
  box.querySelectorAll('.material-card').forEach(function(card){
    card.onclick=function(){selectMaterial(card.getAttribute('data-id'));};
  });
}
function loadMaterials(preferId){
  api('/material').then(function(j){
    var list=j.code==='SUCCESS'?(j.data||[]):[];
    stateMaterials=list;
    if(!list.length){if($('material-list'))$('material-list').innerHTML='<p class="muted">暂无素材，点上方「＋ 新建我的素材」创建第一条。</p>';return;}
    renderMaterials(list, preferId!=null?preferId:(selectedMaterialId||list[0].id));
  });
}
var stateMaterials=[];
function toggleMaterialForm(show){
  var box=$('material-create'); if(!box)return;
  box.hidden=!show;
  if(show){var t=$('m-title');if(t)t.focus();}
}
function saveMaterial(){
  var title=($('m-title').value||'').trim();
  if(!title){Portal.toast('请填写素材标题',false);return;}
  var body={title:title,destination:($('m-dest').value||'').trim(),
    landingUrl:($('m-landing').value||'').trim(),site:segVal('m-site-seg')||'OTA',refId:0};
  post('/material',body).then(function(j){
    Portal.toast(j.message,j.code==='SUCCESS');
    if(j.code==='SUCCESS'){
      $('m-title').value='';$('m-dest').value='';$('m-landing').value='';
      toggleMaterialForm(false);
      loadMaterials(j.data);
    }
  });
}

function readConfig(){
  var sites=[];
  document.querySelectorAll('.p-site:checked').forEach(function(c){sites.push(c.value);});
  return {
    unitPrice:Number(($('p-price')&&$('p-price').value)||0.05),
    budgetPeriod:segVal('p-period-seg')||'TOTAL',
    mediaSites:sites.join(',')||'OTA',
    adSlot:(($('p-slot')&&$('p-slot').value.trim())||'首页推荐位'),
    timeWindow:segVal('p-window-seg')||'ALL',
    startAt:dt('p-start'), endAt:dt('p-end')
  };
}
function submitPlan(e){
  if(e)e.preventDefault();
  var title=($('p-title').value||'').trim();
  var budget=Number($('p-budget').value||0);
  var rate=Number($('p-rate').value||10);
  var materialId=Number($('p-material-id').value||0);
  if(!title){Portal.toast('请填写计划标题',false);return;}
  if(!(budget>0)){Portal.toast('推广预算必须大于 0',false);return;}
  if(!(rate>0&&rate<=100)){Portal.toast('佣金比例需在 0-100 之间',false);return;}
  if(!materialId){Portal.toast('请点选一个推广素材（或先新建一个）',false);return;}
  var cfg=readConfig();
  var body={planId:Number($('p-plan-id').value||0),title:title,
    site:cfg.mediaSites.split(',')[0].toLowerCase(),
    destination:($('p-dest').value||'').trim(),budget:budget,commissionRate:rate,materialId:materialId};
  for(var k in cfg)body[k]=cfg[k];
  post('/audit?action=submit',body).then(function(j){
    Portal.toast(j.message,j.code==='SUCCESS');
    if(j.code==='SUCCESS'){$('p-title').value='';loadPlans(false);loadBrief(false);}
  });
}

function cfgText(p){
  return '单价¥'+esc(p.unitPrice||'0.05')+' · '+esc(p.budgetPeriod||'TOTAL')+' · '+esc(p.mediaSites||'-')+
    ' · '+esc(p.timeWindow||'ALL')+' · '+esc(p.adSlot||'首页推荐位')+(p.endAt?(' · 至'+esc(p.endAt).slice(0,10)):'');
}
function loadPlans(admin){
  api('/audit').then(function(j){
    var list=j.code==='SUCCESS'?j.data:[];
    if(!list.length){$('p-list').innerHTML='<p class="muted">暂无分销计划。填写上方表单即可提交第一条。</p>';return;}
    $('p-list').innerHTML='<table class="m4-table"><tr><th>计划标题</th><th>'+(admin?'资源方':'目的地')+'</th><th>预算上限/已用</th><th>投放配置</th><th>状态</th><th>审核反馈</th><th>推广码</th>'+(admin?'':'<th>操作</th>')+'</tr>'+
      list.map(function(a){
        var ops='';
        if(!admin&&a.status==='PENDING'){
          ops='<button class="btn light small edit-plan" data-id="'+a.id+'" data-title="'+esc(a.title)+'" data-dest="'+esc(a.destination||'')+'" data-budget="'+esc(a.budgetLimit||a.budget||0)+'" data-rate="'+esc(a.commissionRate||10)+'" data-material="'+esc(a.contentId||'')+'">修改</button> '+
              '<button class="btn ghost small withdraw" data-id="'+a.id+'">撤回</button>';
        }
        return '<tr><td>'+esc(a.title)+'</td><td>'+esc(admin?(a.supplier||'资源方'+a.supplierId):(a.destination||'-'))+'</td>'+
          '<td class="money">¥'+esc(a.budgetLimit||a.budget||0)+' / ¥'+esc(a.budgetUsed||0)+'</td>'+
          '<td class="muted" style="font-size:12px">'+cfgText(a)+'</td><td>'+status(a.status)+'</td>'+
          '<td>'+(a.rejectReason?('驳回：'+esc(a.rejectReason)):(a.reviewer?esc(a.reviewer):'-'))+'</td>'+
          '<td>'+(a.promoCode?'<span class="promo-code">'+esc(a.promoCode)+'</span>':'-')+'</td>'+
          (admin?'':'<td>'+(ops||'-')+'</td>')+'</tr>';
      }).join('')+'</table>';
    if(!admin){
      document.querySelectorAll('#p-list .withdraw').forEach(function(b){b.onclick=function(){
        if(!confirm('确认撤回该计划？撤回后可修改并重新提交。'))return;
        post('/audit?action=withdraw',{id:Number(b.getAttribute('data-id'))}).then(function(r){
          Portal.toast(r.message,r.code==='SUCCESS');if(r.code==='SUCCESS')loadPlans(false);
        });
      };});
      document.querySelectorAll('#p-list .edit-plan').forEach(function(b){b.onclick=function(){
        var id=Number(b.getAttribute('data-id'));
        var title=prompt('计划标题',b.getAttribute('data-title'));if(title===null)return;
        var dest=prompt('目的地',b.getAttribute('data-dest'));if(dest===null)return;
        var budget=prompt('预算上限(元)',b.getAttribute('data-budget'));if(budget===null)return;
        var rate=prompt('佣金比例%',b.getAttribute('data-rate'));if(rate===null)return;
        var material=prompt('素材ID',b.getAttribute('data-material'));if(material===null)return;
        var body={id:id,title:title,destination:dest,budget:Number(budget),commissionRate:Number(rate),materialId:Number(material||0)};
        post('/audit?action=update',body).then(function(r){
          Portal.toast(r.message,r.code==='SUCCESS');if(r.code==='SUCCESS')loadPlans(false);
        });
      };});
    }
  });
}
function loadBrief(admin){
  api('/report?group=plan').then(function(j){
    var list=j.code==='SUCCESS'?j.data:[];
    var sum=list.reduce(function(a,p){a.events+=Number(p.events||0);a.clicks+=Number(p.clicks||0);a.commission+=Number(p.commission||0);return a;},{events:0,clicks:0,commission:0});
    $('p-brief').innerHTML='<div class="stat-grid">'+
      stat([[admin?'全站计划':'我的计划',list.length],['投放事件',sum.events],['归因点击',sum.clicks],[admin?'全站佣金 ¥':'我的归因佣金 ¥',sum.commission.toFixed(2)]])+'</div>'+
      (list.length?('<div class="m4-wrap" style="margin-top:16px"><table class="m4-table"><tr><th>计划</th><th>曝光/点击</th><th>广告收入</th><th>归因佣金</th></tr>'+list.slice(0,6).map(function(p){return '<tr><td>'+esc(p.title)+'</td><td>'+p.events+' / '+p.clicks+'</td><td class="money">¥'+esc(p.revenue)+'</td><td class="money">¥'+esc(p.commission)+'</td></tr>';}).join('')+'</table></div>'):'');
  });
}

Portal.init({page:'partner',roles:['SUPPLIER','ADMIN'],gateTitle:'资源方专属页面',
  gateDesc:'资源方中心需要资源方或营销方身份，游客请先登录或注册资源方账号。',
  onReady:function(me){
    var admin=Portal.role()==='ADMIN';
    $('gate').hidden=true; $('partner-body').hidden=false;
    $('partner-title').textContent=admin?'分销计划总览':'我的分销计划';
    $('partner-desc').textContent=admin?'营销方可以查看所有资源方提交的计划与推广码，并在此审核。':'在这里提交分销计划：填好标题、选素材、定预算，提交后由营销方审核，通过后自动生成推广码。';
    $('partner-scope').textContent=admin?'营销方视角 · 全站':'资源方视角 · 仅本人';
    [$('brief-title')].forEach(function(el){if(el)el.textContent=admin?'全站投放效果':'我的投放效果';});

    if(admin){
      // 营销方只审核不提交：隐藏整个提交区（含引导、表单、新建素材）
      var zone=$('submit-zone'); if(zone)zone.style.display='none';
    } else {
      $('partner-form').onsubmit=submitPlan;
      $('btn-add-material').onclick=function(){toggleMaterialForm(true);};
      $('btn-cancel-material').onclick=function(){toggleMaterialForm(false);};
      $('btn-save-material').onclick=saveMaterial;
      bindSeg('m-site-seg');bindSeg('p-period-seg');bindSeg('p-window-seg');
      loadMaterials();
    }
    $('p-btn-query').onclick=function(){
      var code=$('p-query').value.trim();if(!code){Portal.toast('请输入推广码',false);return;}
      api('/campaign?action=public&promo='+encodeURIComponent(code)).then(function(j){
        if(j.code!=='SUCCESS'){$('p-result').innerHTML='<p class="muted">'+esc(j.message)+'</p>';return;}
        var d=j.data;
        $('p-result').innerHTML='<div class="panel" style="margin:10px 0 0;box-shadow:none;background:var(--primary-light)">'+
          '<h3>'+esc(d.title)+'</h3><p>推广码：<span class="promo-code">'+esc(d.promoCode)+'</span></p>'+
          '<p>投放站点：'+esc(d.site)+' · 广告位：'+esc(d.slot)+' · 状态：'+esc(d.status)+'</p>'+
          '<p>目的地：'+esc(d.destination||'-')+' · 预算：¥'+esc(d.budget)+' · 资源方：'+esc(d.supplier||'-')+'</p>'+
          '<p><a class="btn primary small" href="landing.html?promo='+encodeURIComponent(d.promoCode)+'">查看推广落地页 →</a></p></div>';
      });
    };
    loadPlans(admin); loadBrief(admin);
  }
});
})();
