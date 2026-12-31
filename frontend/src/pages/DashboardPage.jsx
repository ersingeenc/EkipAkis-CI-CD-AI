import {
    useEffect,
    useState
} from 'react'

import {
    Link
} from 'react-router'

import {
    ArrowRight,
    RefreshCw
} from 'lucide-react'

import PageHeader
    from '../components/PageHeader'

import Panel
    from '../components/Panel'

import {
    useWorkspace
} from '../context/WorkspaceContext'

import {
    getDashboardSummary
} from '../services/api'


function DashboardPage() {

    const {
        selectedWorkspace
    } = useWorkspace()

    const [
        dashboard,
        setDashboard
    ] = useState(null)

    const [
        loading,
        setLoading
    ] = useState(false)

    const [
        error,
        setError
    ] = useState('')


    useEffect(() => {

        if (selectedWorkspace) {
            loadDashboard()
        } else {
            setDashboard(null)
        }

    }, [
        selectedWorkspace?.id
    ])


    async function loadDashboard() {

        setLoading(true)
        setError('')

        try {

            const data =
                await getDashboardSummary(
                    selectedWorkspace.id
                )

            setDashboard(data)

        } catch (err) {

            setError(
                err.message ||
                'Dashboard yüklenemedi.'
            )

        } finally {

            setLoading(false)
        }
    }


    function formatDate(date) {

        if (!date) {
            return '-'
        }

        return new Date(
            `${date}T00:00:00`
        ).toLocaleDateString(
            'tr-TR'
        )
    }


    if (!selectedWorkspace) {

        return (
            <div className="empty-screen">

        <span>
          Çalışma alanı bulunamadı
        </span>

                <h2>
                    Önce bir workspace oluştur.
                </h2>

                <p>
                    Dashboard verileri seçilen
                    workspace üzerinden gösterilir.
                </p>

                <Link
                    to="/app/workspaces"
                    className="button button-primary"
                >
                    Workspace yönetimi
                </Link>

            </div>
        )
    }


    return (
        <div>

            <PageHeader
                kicker="GENEL BAKIŞ"
                title={
                    selectedWorkspace.name
                }
                description="Ekibin mevcut durumunu tek ekrandan takip et."
                actions={
                    <button
                        className="button button-secondary"
                        onClick={
                            loadDashboard
                        }
                    >
                        <RefreshCw size={15} />

                        Yenile
                    </button>
                }
            />


            {
                error &&
                (
                    <div className="alert alert-danger">
                        {error}
                    </div>
                )
            }


            {
                loading
                    ? (
                        <div className="page-loading">
                            Dashboard yükleniyor...
                        </div>
                    )
                    : dashboard &&
                    (
                        <>
                            <div className="stats-strip">

                                <Stat
                                    label="Ekip"
                                    value={
                                        dashboard.memberCount
                                    }
                                    detail="aktif üye"
                                />

                                <Stat
                                    label="Görev"
                                    value={
                                        dashboard.totalTaskCount
                                    }
                                    detail="toplam"
                                />

                                <Stat
                                    label="Aktif görevim"
                                    value={
                                        dashboard.myActiveTaskCount
                                    }
                                    detail="üzerimde"
                                />

                                <Stat
                                    label="Bugünkü durum"
                                    value={
                                        dashboard.todayStatusCount
                                    }
                                    detail="paylaşım"
                                />

                            </div>


                            <div className="layout-two">

                                <Panel
                                    title="Görev dağılımı"
                                    description="Workspace içindeki görevlerin mevcut durumu."
                                    actions={
                                        <Link
                                            className="panel-link"
                                            to="/app/tasks"
                                        >
                                            Görevler

                                            <ArrowRight
                                                size={14}
                                            />
                                        </Link>
                                    }
                                >

                                    <TaskProgress
                                        label="Bekleyen"
                                        count={
                                            dashboard.todoTaskCount
                                        }
                                        total={
                                            dashboard.totalTaskCount
                                        }
                                    />

                                    <TaskProgress
                                        label="Devam eden"
                                        count={
                                            dashboard.inProgressTaskCount
                                        }
                                        total={
                                            dashboard.totalTaskCount
                                        }
                                    />

                                    <TaskProgress
                                        label="Tamamlanan"
                                        count={
                                            dashboard.doneTaskCount
                                        }
                                        total={
                                            dashboard.totalTaskCount
                                        }
                                    />

                                </Panel>


                                <Panel
                                    title="Blocker görünümü"
                                    description="Ekibin önündeki aktif engeller."
                                    actions={
                                        <Link
                                            className="panel-link"
                                            to="/app/blockers"
                                        >
                                            Blockerlar

                                            <ArrowRight
                                                size={14}
                                            />
                                        </Link>
                                    }
                                >

                                    <div className="blocker-summary">

                                        <SummaryRow
                                            label="Açık"
                                            value={
                                                dashboard.openBlockerCount
                                            }
                                            tone="danger"
                                        />

                                        <SummaryRow
                                            label="Çözülüyor"
                                            value={
                                                dashboard.solvingBlockerCount
                                            }
                                            tone="warning"
                                        />

                                        <SummaryRow
                                            label="Çözüldü"
                                            value={
                                                dashboard.resolvedBlockerCount
                                            }
                                            tone="success"
                                        />

                                    </div>

                                </Panel>

                            </div>


                            <Panel
                                title="Yaklaşan görevler"
                                description="Önümüzdeki 7 gün içinde deadline'ı bulunan görevler."
                                className="section-space"
                            >

                                {
                                    dashboard
                                        .upcomingTasks
                                        ?.length > 0
                                        ? (
                                            <div className="data-table">

                                                <div className="data-table-head task-dashboard-grid">

                          <span>
                            Görev
                          </span>

                                                    <span>
                            Kullanıcı
                          </span>

                                                    <span>
                            Öncelik
                          </span>

                                                    <span>
                            Deadline
                          </span>

                                                </div>


                                                {
                                                    dashboard
                                                        .upcomingTasks
                                                        .map(
                                                            task => (
                                                                <div
                                                                    className="data-table-row task-dashboard-grid"
                                                                    key={
                                                                        task.id
                                                                    }
                                                                >

                                                                    <div>

                                                                        <strong>
                                                                            {
                                                                                task.title
                                                                            }
                                                                        </strong>

                                                                        <small>
                                                                            #
                                                                            {
                                                                                task.id
                                                                            }
                                                                        </small>

                                                                    </div>

                                                                    <span>
                                    Kullanıcı #
                                                                        {
                                                                            task.assignedUserId
                                                                        }
                                  </span>

                                                                    <PriorityBadge
                                                                        value={
                                                                            task.priority
                                                                        }
                                                                    />

                                                                    <span>
                                    {
                                        formatDate(
                                            task.deadline
                                        )
                                    }
                                  </span>

                                                                </div>
                                                            )
                                                        )
                                                }

                                            </div>
                                        )
                                        : (
                                            <div className="panel-empty">
                                                Yaklaşan görev bulunmuyor.
                                            </div>
                                        )
                                }

                            </Panel>


                            <Panel
                                title="Aktif blockerlar"
                                description="Henüz çözüme ulaşmamış ekip engelleri."
                                className="section-space"
                            >

                                {
                                    dashboard
                                        .openBlockers
                                        ?.length > 0
                                        ? (
                                            <div className="compact-list">

                                                {
                                                    dashboard
                                                        .openBlockers
                                                        .map(
                                                            blocker => (
                                                                <div
                                                                    className="compact-list-row"
                                                                    key={
                                                                        blocker.id
                                                                    }
                                                                >

                                                                    <div>

                                                                        <strong>
                                                                            {
                                                                                blocker.title
                                                                            }
                                                                        </strong>

                                                                        <span>
                                      Kullanıcı #
                                                                            {
                                                                                blocker.userId
                                                                            }
                                    </span>

                                                                    </div>

                                                                    <StatusBadge
                                                                        value={
                                                                            blocker.status
                                                                        }
                                                                    />

                                                                </div>
                                                            )
                                                        )
                                                }

                                            </div>
                                        )
                                        : (
                                            <div className="panel-empty">
                                                Aktif blocker bulunmuyor.
                                            </div>
                                        )
                                }

                            </Panel>

                        </>
                    )
            }

        </div>
    )
}


function Stat({
                  label,
                  value,
                  detail
              }) {

    return (
        <div className="stat-cell">

      <span>
        {label}
      </span>

            <div>

                <strong>
                    {value ?? 0}
                </strong>

                <small>
                    {detail}
                </small>

            </div>

        </div>
    )
}


function TaskProgress({
                          label,
                          count,
                          total
                      }) {

    const percentage =
        total > 0
            ? Math.round(
                count / total * 100
            )
            : 0

    return (
        <div className="progress-row">

            <div className="progress-row-top">

        <span>
          {label}
        </span>

                <strong>
                    {count}
                </strong>

            </div>

            <div className="progress-track">

                <div
                    className="progress-value"
                    style={{
                        width:
                            `${percentage}%`
                    }}
                />

            </div>

        </div>
    )
}


function SummaryRow({
                        label,
                        value,
                        tone
                    }) {

    return (
        <div className="summary-row">

            <div>

        <span
            className={
                `summary-dot ${tone}`
            }
        />

                {label}

            </div>

            <strong>
                {value}
            </strong>

        </div>
    )
}


function PriorityBadge({
                           value
                       }) {

    return (
        <span
            className={
                `badge priority-${value}`
            }
        >
      {value}
    </span>
    )
}


function StatusBadge({
                         value
                     }) {

    return (
        <span
            className={
                `badge status-${value}`
            }
        >
      {value}
    </span>
    )
}


export default DashboardPage