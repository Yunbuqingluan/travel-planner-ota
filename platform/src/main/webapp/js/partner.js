(function(){
'use strict';
var $=function(id){return document.getElementById(id);};
var esc=Portal.esc, api=Portal.api, post=Portal.post;
function stat(items){return items.map(function(x){return '<div class="stat-card"><div class="num">'+esc(x[1])+'</div><div class="label">'+esc(x[0])+'</div></div>';}).join('');}
function status(s){return '<span class="status-pill status-'+esc(s)+'">'+esc(s)+'</span>';}
function loadPlans(admin){
  api('/audit').then(function(j){
    var list=j.code==='SUCCESS'?j.data:[];
    if(!list.length){$('p-list').innerHTML='<p class="muted">暂无分销计划</p>';return;}
    $('p-list').innerHTML='<table class="m4-table"><tr><th>计划标题</th><th>'+(admin?'资源方':'目的地')+'</th><th>预算</th><th>状态</th><th>推广码</th><th>审核人</th></tr>'+
      list.map(function(a){return '<tr><td>'+esc(a.title)+'</td><td>'+esc(admin?(a.supplier||'资源方'+a.supplierId):(a.destination||'-'))+'</td><td class="money">¥'+esc(a.budget)+'</td><td>'+status(a.status)+'</td><td>'+(a.promoCode?'<span class="promo-code">'+esc(a.promoCode)+'</span>':'-')+'</td><td>'+esc(a.reviewer||'-')+'</td></tr>';}).join('')+'</table>';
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
    $('partner-desc').textContent=admin?'营销方可以查看所有资源方提交的计划与推广码。':'这里只展示你提交的分销计划；提交时自动绑定当前身份，无法代他人提交。';
    $('partner-scope').textContent=admin?'营销方视角 · 全站':'资源方视角 · 仅本人';
    $('plan-list-title').textContent=admin?'全站分销计划':'我的分销计划';
    $('brief-title').textContent=admin?'全站投放效果':'我的投放效果';
    // 提交计划属于资源方动作，营销方只审核不提交
    if(admin){
      var form=$('partner-form').parentNode;
      var sec=form.closest('.panel')||form.parentNode;
      sec.style.display='none';
    } else {
      $('partner-form').onsubmit=function(e){e.preventDefault();
        post('/audit?action=submit',{planId:Number($('p-plan-id').value),title:$('p-title').value,
          site:$('p-site').value,destination:$('p-dest').value,
          budget:Number($('p-budget').value||0),contentId:Number($('p-content').value||1)}).then(function(j){
          Portal.toast(j.message,j.code==='SUCCESS');
          if(j.code==='SUCCESS'){$('p-title').value='';loadPlans(false);loadBrief(false);}
        });
      };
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
