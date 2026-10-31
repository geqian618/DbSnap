import { createRouter, createWebHistory } from 'vue-router'
import ConnectView from '../views/ConnectView.vue'

const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/',
            name: 'connect',
            component: ConnectView,
            meta: {title: '连接数据库'}
        },
        {
            path: '/document',
            name: 'document',
            component: () => import('../views/DocumentView.vue'),
            meta: {title: 'DbSnap'}
        }
    ]
})

router.afterEach((to) => {
    document.title = to.meta.title || 'DbSnap'
})

export default router
