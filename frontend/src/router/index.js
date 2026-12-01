import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

// ======================================================
// LAZY LOADING — TELAS PÚBLICAS
// ======================================================

const HomeView = () => import('../views/HomeView.vue')
const LoginView = () => import('../views/LoginView.vue')
const CadastroView = () => import('../views/CadastroView.vue')

// ======================================================
// LAZY LOADING — LAYOUT
// ======================================================

const AppLayout = () => import('../layouts/AppLayout.vue')

// ======================================================
// LAZY LOADING — TELAS PRIVADAS
// ======================================================

const DashboardView = () => import('../views/DashboardView.vue')
const ClientesView = () => import('../views/ClientesView.vue')
const UploadView = () => import('../views/UploadView.vue')
const RelatoriosView = () => import('../views/RelatoriosView.vue')
const GraficosView = () => import('../views/GraficosView.vue')
const PerfilView = () => import('../views/PerfilView.vue')
const AdminUsuariosView = () => import('../views/AdminUsuariosView.vue')

// ======================================================
// CONTROLE DE ROLAGEM
// ======================================================

const posicoesRolagem = new Map()

const rotasDashboard = new Set([
  'dashboard',
  'clientes',
  'upload',
  'relatorios',
  'graficos',
  'perfil',
  'admin-usuarios'
])

function ehRotaDashboard(rota) {
  return rotasDashboard.has(rota.name)
}

// ======================================================
// ROTAS DA APLICAÇÃO
// ======================================================

const routes = [
  {
    path: '/',
    name: 'home',
    component: HomeView
  },

  {
    path: '/login',
    name: 'login',
    component: LoginView
  },

  {
    path: '/cadastro',
    name: 'cadastro',
    component: CadastroView
  },

  {
    path: '/app',
    component: AppLayout,

    meta: {
      requiresAuth: true
    },

    redirect: '/app/upload',

    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: DashboardView
      },

      {
        path: 'clientes',
        name: 'clientes',
        component: ClientesView
      },

      {
        path: 'upload',
        name: 'upload',
        component: UploadView
      },

      {
        path: 'relatorios',
        name: 'relatorios',
        component: RelatoriosView
      },

      {
        path: 'graficos',
        name: 'graficos',
        component: GraficosView
      },

      {
        path: 'perfil',
        name: 'perfil',
        component: PerfilView
      },

      {
        path: 'admin/usuarios',
        name: 'admin-usuarios',
        component: AdminUsuariosView,

        meta: {
          requiresAdmin: true
        }
      }
    ]
  }
]

// ======================================================
// CONFIGURAÇÃO DO ROUTER
// ======================================================

const router = createRouter({

  history: createWebHistory(),

  routes,

  scrollBehavior(to, from, savedPosition) {

    if (savedPosition) {
      return savedPosition
    }

    if (ehRotaDashboard(from)) {

      posicoesRolagem.set(from.name, {
        left: window.scrollX,
        top: window.scrollY
      })
    }

    if (ehRotaDashboard(to)) {

      return posicoesRolagem.get(to.name) || {
        left: 0,
        top: 0
      }
    }

    return {
      left: 0,
      top: 0
    }
  }
})

// ======================================================
// PROTEÇÃO DE ROTAS — AUTENTICAÇÃO E ADMINISTRAÇÃO
// ======================================================

router.beforeEach(async (to) => {

  const auth = useAuthStore()

  const requerAutenticacao = to.matched.some(
    rota => rota.meta.requiresAuth
  )

  const requerAdministrador = to.matched.some(
    rota => rota.meta.requiresAdmin
  )

  if (!requerAutenticacao && !requerAdministrador) {
    return true
  }

  try {

    // A sessão continua sendo validada pelo backend.
    const sessaoValida = await auth.verificarSessao()

    if (!sessaoValida) {

      posicoesRolagem.clear()

      return {
        name: 'login'
      }
    }

    if (requerAdministrador && !auth.isAdmin) {

      return {
        name: 'upload'
      }
    }

    return true

  } catch (erro) {

    console.error(
      'Não foi possível verificar a sessão:',
      erro
    )

    return false
  }
})

export default router