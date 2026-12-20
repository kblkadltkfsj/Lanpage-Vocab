;(()=>{
 sound=()=>{const item=current();if(item)VocabApp.speak(item.w)};
 const sync=()=>VocabApp.appearance(document.body.classList.contains('dark'));
 new MutationObserver(sync).observe(document.body,{attributes:true,attributeFilter:['class']});sync();
})();
