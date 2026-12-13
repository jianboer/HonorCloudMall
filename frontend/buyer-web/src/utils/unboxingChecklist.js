/** 根据订单商品名生成开箱/首次使用清单（含演示短视频） */
const DEMO_VIDEOS = {
  digital: 'https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4',
  kitchen: 'https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.webm',
  gift: 'https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4'
}

export function buildUnboxingChecklist(items = []) {
  const names = items.map((it) => `${it.productName || ''} ${it.skuName || ''}`).join(' ')
  const tasks = [
    { id: 'box', text: '核对外包装完整、无破损', done: false },
    { id: 'seal', text: '检查防伪封签 / 配件清单是否齐全', done: false }
  ]
  let videoUrl = null
  let videoTitle = '开箱要点（30 秒）'

  if (/手机|平板|耳机|键盘|笔记本/.test(names)) {
    videoUrl = DEMO_VIDEOS.digital
    videoTitle = '数码开箱与首次开机（演示）'
    tasks.push(
      { id: 'charge', text: '首次开机充电至 50% 以上再深度使用', done: false },
      { id: 'account', text: '登录账号并开启查找设备 / 云备份', done: false },
      { id: 'case', text: '建议加购保护壳或贴膜（可看换购推荐）', done: false }
    )
  }
  if (/苹果|水果|礼盒/.test(names)) {
    videoUrl = videoUrl || DEMO_VIDEOS.gift
    videoTitle = '生鲜礼盒开箱保存提示（演示）'
    tasks.push(
      { id: 'fridge', text: '冷藏保存，尽快食用或榨汁', done: false },
      { id: 'juicer', text: '如需原汁机/水果刀，可用一键加购配套', done: false }
    )
  }
  if (/电饭煲|榨汁|原汁机|保温杯|厨房/.test(names)) {
    videoUrl = videoUrl || DEMO_VIDEOS.kitchen
    videoTitle = '厨电首次使用清洗要点（演示）'
    tasks.push(
      { id: 'wash', text: '首次使用前清水清洗可接触食品部件', done: false },
      { id: 'manual', text: '阅读说明书安全提示后再通电', done: false }
    )
  }
  if (/四件套|床|椅/.test(names)) {
    tasks.push({ id: 'air', text: '开封后通风晾晒再使用', done: false })
  }
  if (tasks.length <= 2) {
    videoUrl = videoUrl || DEMO_VIDEOS.digital
    tasks.push(
      { id: 'photo', text: '开箱拍照留存，便于售后举证', done: false },
      { id: 'warranty', text: '登记保修信息（如有序列号）', done: false }
    )
  }
  return { tasks, videoUrl, videoTitle }
}
