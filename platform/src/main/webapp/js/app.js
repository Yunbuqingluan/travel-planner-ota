(function(){
'use strict';
var BASE='/platform/api';
function $(id){return document.getElementById(id);}
function toast(t,ok){var e=$('toast');e.textContent=t;e.className='toast show '+(ok?'ok':'err');setTimeout(function(){e.className='toast';},2600);}
function api(p,o){return fetch(BASE+p,o).then(function(r){return r.json();});}
function post(p,obj){return api(p,{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify(obj)});}
function refreshMe(){return api('/auth?action=me').then(function(j){
  if(j.code==='SUCCESS'){
    $('who').textContent=j.data.username;$('btn-logout').hidden=false;$('auth-panel').hidden=true;
    api('/auth?action=isAdmin').then(function(a){$('admin-entry').hidden=!(a.code==='SUCCESS'&&a.data===true);});
  } else {
    $('who').textContent='未登录';$('btn-logout').hidden=true;$('admin-entry').hidden=true;
  }
});}
$('btn-login-toggle').onclick=function(){$('auth-panel').hidden=!$('auth-panel').hidden;};
$('auth-form').onsubmit=function(e){
  e.preventDefault();var f=e.target,o={};
  Array.prototype.forEach.call(f.elements,function(el){if(el.name)o[el.name]=el.value;});
  var action=o.action;delete o.action;
  post('/auth?action='+action,o).then(function(j){toast(j.message,j.code==='SUCCESS');refreshMe();});
};
$('btn-logout').onclick=function(){api('/auth?action=logout').then(function(){toast('已退出',true);refreshMe();});};
$('plan-form').onsubmit=function(e){e.preventDefault();
  post('/audit?action=submit',{planId:Number($('plan-id').value),title:$('plan-title').value,
    supplierId:1,site:$('plan-site').value,destination:$('plan-dest').value,
    budget:Number($('plan-budget').value||0),contentId:Number($('plan-content').value||1)}).then(function(j){
    toast(j.message,j.code==='SUCCESS');if(j.code==='SUCCESS')$('plan-title').value='';
  });
};
refreshMe();
})();