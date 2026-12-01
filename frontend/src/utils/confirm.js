// 统一「二次确认」助手
//
// 所有会产生数据变更的操作（提交梳理 / 打卡 / 内容增删改 / 审核等）
// 必须先走这一步，避免误触直接生效。
//
// 用法：
//   const ok = await confirmAction('确认提交本次梳理吗？')
//   if (!ok) return

import { ElMessageBox } from './element'

/**
 * 弹出一次确认框。
 * @param {string} message 提示正文
 * @param {string} title   弹窗标题
 * @param {object} options 额外配置（confirmButtonText / cancelButtonText / type 等）
 * @returns {Promise<boolean>} 用户点「确认」返回 true；取消或关闭返回 false
 */
export async function confirmAction(message, title = '确认操作', options = {}) {
  try {
    await ElMessageBox.confirm(message, title, {
      type: 'warning',
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      closeOnClickModal: false,
      closeOnPressEscape: true,
      distinguishCancelAndClose: true,
      ...options
    })
    return true
  } catch (e) {
    // 'cancel'（点取消）/ 'close'（右上角关闭）都视为「不操作」
    return false
  }
}

/**
 * 高危操作确认（删除等）：按钮文案与配色更明确。
 */
export async function confirmDanger(message, title = '请确认') {
  return confirmAction(message, title, {
    confirmButtonText: '确认删除',
    cancelButtonText: '我再想想',
    type: 'error'
  })
}
