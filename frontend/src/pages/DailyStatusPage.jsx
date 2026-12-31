import {
    useEffect,
    useState
} from 'react'

import {
    Send
} from 'lucide-react'

import PageHeader
    from '../components/PageHeader'

import Panel
    from '../components/Panel'

import {
    useAuth
} from '../context/AuthContext'

import {
    useWorkspace
} from '../context/WorkspaceContext'

import {
    createWorkStatus,
    deleteWorkStatus,
    getWorkspaceStatuses
} from '../services/api'


function DailyStatusPage() {

    const {
        user
    } = useAuth()

    const {
        selectedWorkspace
    } = useWorkspace()

    const [
        statuses,
        setStatuses
    ] = useState([])

    const [
        yesterday,
        setYesterday
    ] = useState('')

    const [
        today,
        setToday
    ] = useState('')

    const [
        error,
        setError
    ] = useState('')


    const canManage =
        user?.role === 'YONETICI' ||
        user?.role === 'TAKIM_LIDERI'


    useEffect(() => {

        if (selectedWorkspace) {
            loadStatuses()
        } else {
            setStatuses([])
        }

    }, [
        selectedWorkspace?.id
    ])


    async function loadStatuses() {

        try {

            const data =
                await getWorkspaceStatuses(
                    selectedWorkspace.id
                )

            setStatuses(
                data || []
            )

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleSubmit(
        event
    ) {

        event.preventDefault()

        try {

            await createWorkStatus({
                workspaceId:
                selectedWorkspace.id,

                yesterday,
                today
            })

            setYesterday('')
            setToday('')

            await loadStatuses()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleDelete(
        status
    ) {

        if (
            !window.confirm(
                'Durum kaydı silinsin mi?'
            )
        ) {
            return
        }

        try {

            await deleteWorkStatus(
                status.id
            )

            await loadStatuses()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    function formatDate(
        value
    ) {

        return new Date(
            `${value}T00:00:00`
        ).toLocaleDateString(
            'tr-TR',
            {
                day: '2-digit',
                month: 'long',
                year: 'numeric'
            }
        )
    }


    if (!selectedWorkspace) {

        return (
            <div className="empty-screen">
                Workspace seçilmedi.
            </div>
        )
    }


    return (
        <div>

            <PageHeader
                kicker="GÜNLÜK AKIŞ"
                title="Günlük durum"
                description="Ekip üyelerinin günlük ilerlemesini takip et."
            />


            {
                error &&
                (
                    <div className="alert alert-danger">
                        {error}
                    </div>
                )
            }


            <Panel
                title="Bugünkü güncellemen"
                description="Kısa ve net bir durum paylaşımı yap."
            >

                <form
                    className="daily-composer"
                    onSubmit={
                        handleSubmit
                    }
                >

                    <label>

            <span>
              Dün ne yaptın?
            </span>

                        <textarea
                            value={
                                yesterday
                            }
                            onChange={
                                event =>
                                    setYesterday(
                                        event.target.value
                                    )
                            }
                            required
                        />

                    </label>


                    <label>

            <span>
              Bugün ne yapacaksın?
            </span>

                        <textarea
                            value={
                                today
                            }
                            onChange={
                                event =>
                                    setToday(
                                        event.target.value
                                    )
                            }
                            required
                        />

                    </label>


                    <div className="daily-composer-footer">

            <span>
              Bu workspace'teki ekip
              üyeleri paylaşımını görebilir.
            </span>

                        <button
                            className="button button-primary"
                        >
                            <Send size={15} />

                            Paylaş
                        </button>

                    </div>

                </form>

            </Panel>


            <Panel
                title="Ekip akışı"
                description="Son günlük durum paylaşımları."
                className="section-space"
            >

                <div className="timeline">

                    {
                        statuses.map(
                            status => (
                                <article
                                    className="timeline-entry"
                                    key={
                                        status.id
                                    }
                                >

                                    <div className="timeline-marker">

                    <span>
                      {
                          status.userId
                      }
                    </span>

                                    </div>


                                    <div className="timeline-content">

                                        <div className="timeline-heading">

                                            <div>

                                                <strong>
                                                    Kullanıcı #
                                                    {
                                                        status.userId
                                                    }
                                                </strong>

                                                <span>
                          {
                              formatDate(
                                  status.statusDate
                              )
                          }
                        </span>

                                            </div>


                                            {
                                                canManage &&
                                                (
                                                    <button
                                                        className="text-danger"
                                                        onClick={
                                                            () =>
                                                                handleDelete(
                                                                    status
                                                                )
                                                        }
                                                    >
                                                        Sil
                                                    </button>
                                                )
                                            }

                                        </div>


                                        <div className="daily-columns">

                                            <div>

                        <span>
                          DÜN
                        </span>

                                                <p>
                                                    {
                                                        status.yesterday
                                                    }
                                                </p>

                                            </div>

                                            <div>

                        <span>
                          BUGÜN
                        </span>

                                                <p>
                                                    {
                                                        status.today
                                                    }
                                                </p>

                                            </div>

                                        </div>

                                    </div>

                                </article>
                            )
                        )
                    }


                    {
                        statuses.length === 0 &&
                        (
                            <div className="panel-empty">
                                Henüz paylaşım yapılmamış.
                            </div>
                        )
                    }

                </div>

            </Panel>

        </div>
    )
}

export default DailyStatusPage