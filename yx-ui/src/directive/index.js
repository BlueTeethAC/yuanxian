import { hasPermi, hasRole } from '@/utils/permission'

export default {
  install(app) {
    app.directive('hasPermi', hasPermi)
    app.directive('hasRole', hasRole)
  }
}
