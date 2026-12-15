(function(){
'use strict';
var $=function(id){return document.getElementById(id);};
var esc=Portal.esc, api=Portal.api, post=Portal.post;
function load(admin){
  api('/campaign').then(function(j){
    var list=j.code==='SUCCESS'?j.data:[];
    if(!list.length){$('campaign-list').innerHTML='<p class="muted">暂无投放活动。资源方提交计划并经营销方审核通过后，系统会自动生成投放活动。</p>';return;}
    $('campaign-list').innerHTML='<table class="m4-table"><tr><th>推广码</th><th>所属计划</th>'+
      (admin?'<th>资源方</th>':'')+'<th>站点</th><th>广告位</th><th>状态</th><th>操作</th></tr>'+
      list.map(function(c){
        var op='<button class="btn '+(c.status==='ON'?'danger':'primary')+' small toggle" data-id="'+c.id+'">'+(c.status==='ON'?'停用':'启用')+'</button>';
        return '<tr><td><span class="promo-code">'+esc(c.promoCode)+'</span></td><td>'+esc(c.title||'计划'+c.planId)+'</td>'+
          (admin?'<td>'+esc(c.supplier||'-')+'</td>':'')+
          '<td>'+esc(c.site)+'</td><td>'+esc(c.slot)+'</td><td><span class="status-pill status-'+esc(c.status)+'">'+esc(c.status)+'</span></td><td>'+op+'</td></tr>';
      }).join('')+'</table>';
    document.querySelectorAll('.toggle').forEach(function(b){b.onclick=function(){
      post('/campaign',{id:Number(b.getAttribute('data-id'))}).then(function(j){Portal.toast(j.message,j.code==='SUCCESS');load(admin);});
    };});
  });
}
Portal.init({page:'campaigns',roles:['SUPPLIER','ADMIN'],gateTitle:'投放活动需登录后查看',
  gateDesc:'资源方可查看并启停自己计划下的活动，营销方可管理全站活动。',
  onReady:function(me){
    var admin=Portal.role()==='ADMIN';
    $('gate').hidden=true; $('campaign-body').hidden=false;
    $('campaign-title').textContent=admin?'全站投放活动':'我的投放活动';
    $('campaign-desc').textContent=admin?'营销方可统一管理所有资源方的投放位与启停状态。':'这里只显示你提交的计划所产生的投放活动，无法操作其他资源方的活动。';
    $('campaign-scope').textContent=admin?'营销方视角 · 全站':'资源方视角 · 仅本人';
    $('campaign-note').textContent=admin?'当前为全站视图，可启停任意资源方的投放活动。':'当前为资源方视图，列表与启停操作均限定在自己的计划范围内。';
    $('btn-refresh').onclick=function(e){e.preventDefault();load(admin);};
    load(admin);
  }
});
})();
