import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Clock from '../views/Clock.vue'
import Records from '../views/Records.vue'
import Employees from '../views/Employees.vue'
import Devices from '../views/Devices.vue'
import Rules from '../views/Rules.vue'
import Report from '../views/Report.vue'
import AiAssistant from '../views/AiAssistant.vue'
import Knowledge from '../views/Knowledge.vue'

const routes = [
    { path: '/', redirect: '/clock' },
    { path: '/login', component: Login },
    { path: '/clock', component: Clock, meta: { requiresAuth: true } },
    { path: '/records', component: Records, meta: { requiresAuth: true } },
    { path: '/employees', component: Employees, meta: { requiresAuth: true, roles: ['admin'] } },
    { path: '/devices', component: Devices, meta: { requiresAuth: true, roles: ['admin'] } },
    { path: '/rules', component: Rules, meta: { requiresAuth: true, roles: ['admin'] } },
    { path: '/report', component: Report, meta: { requiresAuth: true, roles: ['admin'] } },
    {
        path: '/knowledge',
        component: Knowledge,
        meta: { requiresAuth: true, roles: ['admin'] }
    },
    {
        path: '/ai',
        component: AiAssistant,
        meta: { requiresAuth: true }
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const stored = localStorage.getItem('user')
    const user = stored ? JSON.parse(stored) : null
    if (to.meta.requiresAuth && !user) {
        next('/login')
    } else if (to.meta.roles && !to.meta.roles.includes(user?.role)) {
        next('/clock')
    } else {
        next()
    }
})

export default router