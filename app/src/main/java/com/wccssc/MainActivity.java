
<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Air Touch</title>
<style>
*{box-sizing:border-box}
body{
 margin:0;background:#090d18;color:white;
 font-family:Arial;text-align:center;
}
header{padding:20px;color:#65eaff;font-size:25px}
.panel{
 margin:15px;padding:18px;
 background:#151d30;border-radius:20px;
}
#camera{
 width:100%;max-height:270px;
 object-fit:cover;border-radius:15px;
 transform:scaleX(-1);
}
#preview{position:relative}
#dot{
 position:absolute;width:18px;height:18px;
 background:#00ffae;border-radius:50%;
 box-shadow:0 0 20px #00ffae;
 display:none;pointer-events:none;
}
button{
 background:#00bfa5;color:#001b18;
 border:0;border-radius:12px;
 padding:15px 25px;font-size:17px;
 font-weight:bold;margin:10px;
}
#status{font-size:18px;color:#65eaff}
</style>
</head>
<body>

<header> AIR TOUCH </header>

<div class="panel">
<h3>التحكم بالإيماءات</h3>
<div id="preview">
<video id="camera" autoplay playsinline></video>
<div id="dot"></div>
</div>
<p id="status">الكاميرا متوقفة</p>
<button onclick="startCamera()">تشغيل الكاميرا</button>
<button onclick="stopCamera()">إيقاف</button>
</div>

<div class="panel">
<h3>حركة اليد</h3>
<p id="gesture">بانتظار اليد...</p>
<p>ارفع سبابتك للتجربة</p>
</div>

<script type="module">
import {FilesetResolver, HandLandmarker}
from "https://cdn.jsdelivr.net/npm/@mediapipe/tasks-vision@0.10.14";

const video=document.getElementById("camera");
const dot=document.getElementById("dot");
const status=document.getElementById("status");
const gesture=document.getElementById("gesture");
let stream,detector,running=false,lastTime=-1;

async function startCamera(){
 try{
  const vision=await FilesetResolver.forVisionTasks(
  "https://cdn.jsdelivr.net/npm/@mediapipe/tasks-vision@0.10.14/wasm");

  detector=await HandLandmarker.createFromOptions(vision,{
   baseOptions:{
    modelAssetPath:
    "https://storage.googleapis.com/mediapipe-models/hand_landmarker/hand_landmarker/float16/1/hand_landmarker.task",
    delegate:"GPU"
   },
   runningMode:"VIDEO",
   numHands:1
  });

  stream=await navigator.mediaDevices.getUserMedia({
   video:{facingMode:"user"},
   audio:false
  });

  video.srcObject=stream;
  await video.play();
  running=true;
  status.textContent="الكاميرا تعمل";
  detect();
 }catch(e){
  status.textContent="تعذر تشغيل الكاميرا: "+e.message;
 }
}

function detect(){
 if(!running)return;
 if(video.currentTime!==lastTime && detector){
  lastTime=video.currentTime;
  const result=detector.detectForVideo(video,performance.now());
  if(result.landmarks.length){
   const hand=result.landmarks[0];
   const finger=hand[8];
   dot.style.display="block";
   dot.style.left=(1-finger.x)*video.clientWidth+"px";
   dot.style.top=finger.y*video.clientHeight+"px";

   const indexUp=hand[8].y<hand[6].y;
   const middleUp=hand[12].y<hand[10].y;
   const ringUp=hand[16].y<hand[14].y;
   const pinkyUp=hand[20].y<hand[18].y;

   if(indexUp&&!middleUp){
    gesture.textContent="☝️ سبابة: تحريك المؤشر";
   }else if(indexUp&&middleUp&&ringUp&&pinkyUp){
    gesture.textContent="✋ كف مفتوح";
   }else{
    gesture.textContent="تم اكتشاف اليد";
   }
  }else{
   dot.style.display="none";
   gesture.textContent="لم يتم العثور على يد";
  }
 }
 requestAnimationFrame(detect);
}

function stopCamera(){
 running=false;
 if(stream)stream.getTracks().forEach(t=>t.stop());
 video.srcObject=null;
 dot.style.display="none";
 status.textContent="الكاميرا متوقفة";
 gesture.textContent="بانتظار اليد...";
}
</script>
</body>
</html>
