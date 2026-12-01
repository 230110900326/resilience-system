// Element Plus 编程式 API（ElMessage / ElMessageBox）的统一出口。
//
// 按需引入后，模板里的 <el-xxx> 由 unplugin-vue-components 自动处理（含样式），
// 但 ElMessage / ElMessageBox 这类「函数式调用」编译器扫不出来，
// 需要在这里手动引入实现与样式，否则弹层会没有样式。
//
// 注意：必须从组件的具体路径导入，不能从 'element-plus' 根路径导入，
// 否则会把全部组件与图标拉进产物，按需引入就白做了。
import { ElMessage as _ElMessage } from 'element-plus/es/components/message/index'
import { ElMessageBox } from 'element-plus/es/components/message-box/index'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'

// ElMessage 默认出现在顶部中央，包一层改为右下角浮出，避免压住顶栏。
const DEFAULT_OPTIONS = { placement: 'bottom-right', offset: 24 }

function withDefaults(options) {
  return { ...DEFAULT_OPTIONS, ...options }
}

const ElMessage = Object.assign(
  (options) => {
    if (typeof options === 'string') {
      return _ElMessage(withDefaults({ message: options }))
    }
    return _ElMessage(withDefaults(options))
  },
  {
    success: (options) => _ElMessage.success(withDefaults(typeof options === 'string' ? { message: options } : options)),
    warning: (options) => _ElMessage.warning(withDefaults(typeof options === 'string' ? { message: options } : options)),
    error: (options) => _ElMessage.error(withDefaults(typeof options === 'string' ? { message: options } : options)),
    info: (options) => _ElMessage.info(withDefaults(typeof options === 'string' ? { message: options } : options)),
    closeAll: () => _ElMessage.closeAll()
  }
)

export { ElMessage, ElMessageBox }
export default { ElMessage, ElMessageBox }
