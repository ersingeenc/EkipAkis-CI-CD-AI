import {
    NavLink,
    Outlet,
    useLocation,
    useNavigate
} from 'react-router'

import {
    LayoutDashboard,
    Users,
    CheckSquare2,
    MessageSquareText,
    ShieldAlert,
    LogOut,
    ChevronDown
} from 'lucide-react'

import {
    useAuth
} from '../context/AuthContext'

import {
    useWorkspace
} from '../context/WorkspaceContext'


function AppLayout() {

    const {
        user,
        logout
    } = useAuth()

    const {
        workspaces,
        selectedWorkspaceId,
        selectWorkspace
    } = useWorkspace()

    const navigate =
        useNavigate()

    const location =
        useLocation()


    const navigation = [
        {
            path: '/app',
            title: 'Dashboard',
            icon: LayoutDashboard,
            end: true
        },
        {
            path: '/app/workspaces',
            title: 'Workspace',
            icon: Users
        },
        {
            path: '/app/tasks',
            title: 'Görevler',
            icon: CheckSquare2
        },
        {
            path: '/app/statuses',
            title: 'Günlük Durum',
            icon: MessageSquareText
        },
        {
            path: '/app/blockers',
            title: 'Blocker',
            icon: ShieldAlert
        }
    ]


    function handleLogout() {

        logout()

        navigate(
            '/login',
            {
                replace: true
            }
        )
    }


    function getRoleText(role) {

        if (role === 'YONETICI') {
            return 'Yönetici'
        }

        if (role === 'TAKIM_LIDERI') {
            return 'Takım Lideri'
        }

        return 'Üye'
    }


    function getInitials(name) {

        if (!name) {
            return 'EA'
        }

        return name
            .split(' ')
            .slice(0, 2)
            .map(
                part => part[0]
            )
            .join('')
            .toUpperCase()
    }


    function getPageName() {

        if (
            location.pathname === '/app'
        ) {
            return 'Dashboard'
        }

        const item =
            navigation.find(
                nav =>
                    nav.path !== '/app' &&
                    location.pathname.startsWith(
                        nav.path
                    )
            )

        return item?.title ||
            'EkipAkış'
    }


    return (
        <div className="app-shell">

            <aside className="sidebar">

                <div className="brand">

                    <div className="brand-symbol">
                        EA
                    </div>

                    <div className="brand-copy">

                        <strong>
                            EkipAkış
                        </strong>

                        <span>
              Team workspace
            </span>

                    </div>

                </div>


                <div className="sidebar-section-label">
                    ÇALIŞMA ALANI
                </div>


                <nav className="main-nav">

                    {
                        navigation.map(
                            item => {

                                const Icon =
                                    item.icon

                                return (
                                    <NavLink
                                        key={item.path}
                                        to={item.path}
                                        end={item.end}
                                        className={
                                            ({ isActive }) =>
                                                isActive
                                                    ? 'main-nav-item active'
                                                    : 'main-nav-item'
                                        }
                                    >

                                        <Icon size={18} />

                                        <span>
                      {item.title}
                    </span>

                                    </NavLink>
                                )
                            }
                        )
                    }

                </nav>


                <div className="sidebar-account">

                    <div className="account-avatar">

                        {getInitials(
                            user?.name
                        )}

                    </div>

                    <div className="account-copy">

                        <strong>
                            {user?.name}
                        </strong>

                        <span>
              {getRoleText(
                  user?.role
              )}
            </span>

                    </div>


                    <button
                        className="sidebar-icon-button"
                        onClick={
                            handleLogout
                        }
                        title="Çıkış yap"
                    >
                        <LogOut size={17} />
                    </button>

                </div>

            </aside>


            <div className="app-main">

                <header className="app-topbar">

                    <div className="topbar-title">

            <span>
              EkipAkış
            </span>

                        <strong>
                            {getPageName()}
                        </strong>

                    </div>


                    <div className="workspace-switcher">

            <span>
              Workspace
            </span>

                        <div className="workspace-select-wrap">

                            <select
                                value={
                                    selectedWorkspaceId || ''
                                }
                                onChange={
                                    event =>
                                        selectWorkspace(
                                            event.target.value
                                        )
                                }
                            >

                                {
                                    workspaces.length === 0 &&
                                    (
                                        <option value="">
                                            Workspace yok
                                        </option>
                                    )
                                }

                                {
                                    workspaces.map(
                                        workspace => (
                                            <option
                                                key={
                                                    workspace.id
                                                }
                                                value={
                                                    workspace.id
                                                }
                                            >
                                                {workspace.name}
                                            </option>
                                        )
                                    )
                                }

                            </select>

                            <ChevronDown
                                size={15}
                            />

                        </div>

                    </div>

                </header>


                <main className="page-wrapper">

                    <Outlet />

                </main>

            </div>

        </div>
    )
}

export default AppLayout