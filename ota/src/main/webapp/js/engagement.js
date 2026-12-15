(function(){
'use strict';
var TA=window.TravelAuth;
var seg=(location.pathname.split('/')[1]||'ota');
var BASE='/'+seg+'/api';
function $(id){return document.getElementById(id);}
function api(p,o){var f=(TA&&TA.apiFetch)?TA.apiFetch:fetch;return f(BASE+p,o).then(function(r){return r.json();});}
function post(obj){return api('/engagement',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function tip(t){var e=$('toast');if(!e)return;e.textContent=t;e.className='toast show ok';setTimeout(function(){e.className='toast';},2200);}
var Engagement={
  toggle:function(refId){
    if(!TA||!TA.isLogin()){tip('请先登录再收藏');return;}
    post({type:'favorite',refId:refId,add:1}).then(function(r){tip(r.code==='SUCCESS'?'已加入收藏':r.message);});
  },
  track:function(refId){
    if(!TA||!TA.isLogin())return;
    post({type:'history',refId:refId});
  },
  list:function(kind){return api('/engagement?type='+encodeURIComponent(kind));},
  renderPage:function(kind,sourceApi){
    if(!TA||!TA.isLogin()){$('eng-list').innerHTML='<p class="muted">请先登录，再查看'+ (kind==='favorite'?'我的收藏':'浏览足迹')+'。</p>';return;}
    Promise.all([api(sourceApi),Engagement.list(kind)]).then(function(a){
      var all=a[0].code==='SUCCESS'?a[0].data:[];
      var rows=a[1].code==='SUCCESS'?a[1].data:[];
      var map={};all.forEach(function(x){map[x.id]=x;});
      var box=$('eng-list');
      if(!rows.length){box.innerHTML='<p class="muted">'+(kind==='favorite'?'还没有收藏':'还没有浏览记录')+'</p>';return;}
      box.innerHTML='<div class="grid">'+rows.map(function(r){
        var item=map[r.refId];
        if(!item)return '';
        return '<article class="card"><div class="card-cover">'+window.coverHtml(item.coverUrl,'⭐')+'</div>'+
          '<div class="card-body"><h3>'+String(item.title||'').replace(/[&<>]/g,'')+'</h3>'+
          '<p class="summary">'+(item.city||item.destination||'')+' · '+escTime(r.createdAt)+'</p>'+
          '<a class="btn primary small" href="detail.html?id='+r.refId+'">查看详情</a></div></article>';
      }).join('')+'</div>';
    });
  }
};
function escTime(s){return String(s||'').replace('T',' ').slice(0,19);}
window.Engagement=Engagement;
})();
