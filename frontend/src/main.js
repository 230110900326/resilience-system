import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import './styles/main.css'

// 只注册项目真正用到的图标，而不是把 2900+ 个图标全量打进产物。
// 新增图标时往这个列表里加一行即可（模板里写 <el-icon><Xxx /></el-icon>）。
import {
  ArrowDown,
  ArrowLeft,
  ArrowRight,
  Calendar,
  ChatDotRound,
  Check,
  CircleCheck,
  Clock,
  Close,
  Collection,
  Compass,
  DataAnalysis,
  DataBoard,
  Edit,
  Grid,
  Key,
  Message,
  Notebook,
  Plus,
  Position,
  Reading,
  Refresh,
  Search,
  Setting,
  Suitcase,
  Sunny,
  SwitchButton,
  Tickets,
  TrendCharts,
  Trophy,
  User,
  UserFilled,
  WarningFilled
} from '@element-plus/icons-vue'

const app = createApp(App)
app.use(createPinia())
app.use(router)
// 注意：这里不再 app.use(ElementPlus)。
// Element Plus 改为「按需引入」——unplugin-vue-components 会在编译时扫描模板，
// 只把真实用到的组件及其样式打进产物；组件的中文语言包由
// App.vue 里的 <el-config-provider> 提供。
const icons = {
  ArrowDown, ArrowLeft, ArrowRight, Calendar, ChatDotRound, Check, CircleCheck,
  Clock, Close, Collection, Compass, DataAnalysis, DataBoard, Edit, Grid, Key,
  Message, Notebook, Plus, Position, Reading, Refresh, Search, Setting,
  Suitcase, Sunny, SwitchButton, Tickets, TrendCharts, Trophy, User, UserFilled,
  WarningFilled
}
for (const [key, component] of Object.entries(icons)) {
  app.component(key, component)
}
app.mount('#app')
