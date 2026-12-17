(function(){
'use strict';
var BASE='/platform/api';
var LABEL={VISITOR:'游客',SUPPLIER:'分销资源方',ADMIN:'营销平台管理员',TOURIST:'游客',SITE_ADMIN:'站点管理员',SITE_SUPPLIER:'站点资源方',WEBMASTER:'媒体站长'};
var AUTH_KEY='travel_auth';
var me=null;
function $(id){return document.getElementById(id);}
function esc(s){return String(s==null?'':s).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function toast(t,ok){var e=$('toast');if(!e)return;e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
/* 与三站共用 localStorage 令牌：平台后端同时接受会话与 Bearer token */
function authRead(){try{return JSON.parse(localStorage.getItem(AUTH_KEY)||'null');}catch(e){return null;}}
function authSave(u){if(u)localStorage.setItem(AUTH_KEY,JSON.stringify(u));else localStorage.removeItem(AUTH_KEY);}
function api(p,o){
  o=o||{};
  var headers=new Headers(o.headers||{});
  var a=authRead();
  if(a&&a.token)headers.set('Authorization','Bearer '+a.token);
  var opt={};for(var k in o)if(Object.prototype.hasOwnProperty.call(o,k))opt[k]=o[k];
  opt.headers=headers;
  return fetch(BASE+p,opt).then(function(r){return r.json();});
}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function rawRole(){var r=me?String(me.role||'VISITOR').toUpperCase():'VISITOR';return r==='TOURIST'?'VISITOR':r;}
/* 站点资源方已在服务端与平台资源方统一数据归属，允许进入资源方中心；站点管理员仍只在各自站点有效 */
function role(){var r=rawRole();if(r==='SITE_SUPPLIER')return 'SUPPLIER';return r==='SITE_ADMIN'?'VISITOR':r;}
function label(){return LABEL[rawRole()]||'游客';}

function decorate(page){
  document.querySelectorAll('[data-roles]').forEach(function(el){
    var allow=(el.getAttribute('data-roles')||'').split(',').map(function(x){return x.trim().toUpperCase();});
    if(allow.indexOf(role())<0){ el.hidden=true; el.style.display='none'; }
    else { el.hidden=false; el.style.display=''; }
  });
  document.querySelectorAll('.nav a[data-page]').forEach(function(a){
    if(a.getAttribute('data-page')===page) a.classList.add('active');
  });
  var who=$('who');
  if(who){
    var name=me?(me.username+(me.displayName&&me.displayName!==me.username?'（'+me.displayName+'）':'')):'游客';
    who.innerHTML='<span class="role-chip">'+esc(label())+'</span> '+esc(name);
  }
  var bl=$('btn-login-toggle'); if(bl) bl.hidden=role()!=='VISITOR';
  var bo=$('btn-logout'); if(bo) bo.hidden=role()==='VISITOR';
}

function buildLogin(){
  if($('login-mask')) return;
  var mask=document.createElement('div');
  mask.className='login-mask'; mask.id='login-mask'; mask.hidden=true;
  mask.innerHTML='<div class="login-box"><h3>登录营销平台</h3>'+
    '<input id="lg-user" placeholder="用户名" autocomplete="username">'+
    '<input id="lg-pass" type="password" placeholder="密码" autocomplete="current-password">'+
    '<select id="lg-action"><option value="login">登录已有账号</option><option value="register">注册资源方账号</option></select>'+
    '<button class="btn primary" id="lg-submit">提交</button>'+
    '<div class="hint">游客无需登录即可浏览推荐与推广活动；资源方登录后只能看到自己的计划与效果；营销方登录后进入全站后台。</div>'+
    '<div class="demo-account"><b>演示账号</b><br>营销方：admin / admin123（全站审核、投放、佣金）<br>分销资源方：supplier1 / supplier123（另有 supplier2、supplier3，只看自己名下数据）<br>站点管理员：ota_admin / guide_admin / vlog_admin / site123456（仅对应站点，不能进营销后台）<br>站点资源方：ota_supplier / guide_supplier / vlog_supplier / site123456<br>媒体站长：webmaster_guide / webmaster_vlog / site123456（只看本站曝光点击结算）<br>公开注册仅允许分销资源方，无法注册营销方与站点账号。</div>'+
    '<button class="btn small" id="lg-close" style="background:#F1F5F9;color:#334155;margin-top:14px">关闭</button></div>';
  document.body.appendChild(mask);
  $('lg-close').onclick=function(){mask.hidden=true;};
  mask.onclick=function(e){if(e.target===mask) mask.hidden=true;};
  /* 右上角按钮必须能打开登录框：此前只绑定了 data-action=login 的元素 */
  var headerBtn=$('btn-login-toggle');
  if(headerBtn)headerBtn.onclick=function(){mask.hidden=false;};
  $('lg-submit').onclick=function(){
    var action=$('lg-action').value;
    var body={username:$('lg-user').value.trim(),password:$('lg-pass').value};
    if(action==='register')body.role='SUPPLIER';
    post('/auth?action='+action,body).then(function(j){
      toast(j.message,j.code==='SUCCESS');
      if(j.code==='SUCCESS'&&action==='register'){$('lg-action').value='login';return;}
      if(j.code==='SUCCESS'){
        var d=j.data||{};
        authSave({username:d.username,role:d.role,openid:d.openid,token:d.token,memberId:d.memberId,displayName:d.displayName});
        location.reload();
      }
    });
  };
  document.querySelectorAll('[data-action="login"]').forEach(function(el){
    el.onclick=function(e){if(e)e.preventDefault();mask.hidden=false;};
  });
  var lo=$('btn-logout');
  if(lo) lo.onclick=function(){api('/auth?action=logout').then(function(){authSave(null);location.href='index.html';});};
}

function showGate(title,desc){
  var gate=$('gate'); var body=$('page-body');
  if(body) body.hidden=true;
  if(gate){
    gate.hidden=false;
    gate.innerHTML='<div class="gate-card"><div class="icon">🔒</div><h2>'+esc(title)+'</h2>'+
      '<p>'+esc(desc)+'</p><p class="muted">资源方：supplier1 / supplier123 · 营销方：admin / admin123</p>'+
      '<a class="btn primary" href="index.html">返回首页登录</a></div>';
  }
}

function init(opts){
  opts=opts||{};
  return api('/auth?action=me').then(function(j){
    me=j.code==='SUCCESS'?j.data:null;
    decorate(opts.page||'');
    buildLogin();
    if(opts.roles && opts.roles.length && opts.roles.indexOf(role())<0){
      showGate(opts.gateTitle||'当前身份无权查看','该页面仅对'+(opts.roles.join(' / '))+'开放。');
      return null;
    }
    if(opts.onReady) opts.onReady(me);
    return me;
  });
}

window.Portal={init:init,api:api,post:post,esc:esc,toast:toast,role:role,label:label,me:function(){return me;}};
})();
