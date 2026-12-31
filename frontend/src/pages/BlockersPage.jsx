import {
    useEffect,
    useMemo,
    useState
} from 'react'

import {
    Plus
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
    createBlocker,
    deleteBlocker,
    getWorkspaceBlockers,
    updateBlockerStatus
} from '../services/api'


function BlockersPage() {

    const {
        user
    } = useAuth()

    const {
        selectedWorkspace
    } = useWorkspace()

    const [
        blockers,
        setBlockers
    ] = useState([])

    const [
        createOpen,
        setCreateOpen
    ] = useState(false)

    const [
        filter,
        setFilter
    ] = useState('ALL')

    const [
        error,
        setError
    ] = useState('')


    const [
        form,
        setForm
    ] = useState({
        title: '',
        description: '',
        taskId: '',
        priority: 'ORTA'
    })


    const canManage =
        user?.role === 'YONETICI' ||
        user?.role === 'TAKIM_LIDERI'


    useEffect(() => {

        if (selectedWorkspace) {
            loadBlockers()
        } else {
            setBlockers([])
        }

    }, [
        selectedWorkspace?.id
    ])


    async function loadBlockers() {

        try {

            const data =
                await getWorkspaceBlockers(
                    selectedWorkspace.id
                )

            setBlockers(
                data || []
            )

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    const filtered =
        useMemo(
            () =>
                blockers.filter(
                    blocker =>
                        filter === 'ALL' ||
                        blocker.status ===
                        filter
                ),
            [
                blockers,
                filter
            ]
        )


    async function handleCreate(
        event
    ) {

        event.preventDefault()

        try {

            await createBlocker({
                workspaceId:
                selectedWorkspace.id,

                taskId:
                    form.taskId
                        ? Number(
                            form.taskId
                        )
                        : null,

                title:
                form.title,

                description:
                form.description,

                priority:
                form.priority
            })

            setForm({
                title: '',
                description: '',
                taskId: '',
                priority: 'ORTA'
            })

            setCreateOpen(false)

            await loadBlockers()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleStatus(
        blocker,
        status
    ) {

        try {

            await updateBlockerStatus(
                blocker.id,
                status
            )

            await loadBlockers()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleDelete(
        blocker
    ) {

        if (
            !window.confirm(
                'Blocker silinsin mi?'
            )
        ) {
            return
        }

        try {

            await deleteBlocker(
                blocker.id
            )

            await loadBlockers()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    function canEdit(
        blocker
    ) {

        return (
            canManage ||
            blocker.userId ===
            user.id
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
                kicker="ENGEL TAKİBİ"
                title="Blocker"
                description="Ekibin ilerlemesini durduran konuları tek yerde yönet."
                actions={
                    <button
                        className="button button-primary"
                        onClick={
                            () =>
                                setCreateOpen(
                                    !createOpen
                                )
                        }
                    >
                        <Plus size={16} />

                        Blocker ekle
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
                createOpen &&
                (
                    <Panel
                        title="Yeni blocker"
                        className="section-space"
                    >

                        <form
                            className="form-grid"
                            onSubmit={
                                handleCreate
                            }
                        >

                            <Field label="Başlık">

                                <input
                                    value={
                                        form.title
                                    }
                                    onChange={
                                        event =>
                                            setForm({
                                                ...form,
                                                title:
                                                event.target.value
                                            })
                                    }
                                    required
                                />

                            </Field>


                            <Field label="Task ID">

                                <input
                                    type="number"
                                    min="1"
                                    placeholder="Opsiyonel"
                                    value={
                                        form.taskId
                                    }
                                    onChange={
                                        event =>
                                            setForm({
                                                ...form,
                                                taskId:
                                                event.target.value
                                            })
                                    }
                                />

                            </Field>


                            <Field label="Öncelik">

                                <select
                                    value={
                                        form.priority
                                    }
                                    onChange={
                                        event =>
                                            setForm({
                                                ...form,
                                                priority:
                                                event.target.value
                                            })
                                    }
                                >

                                    <option value="DUSUK">
                                        Düşük
                                    </option>

                                    <option value="ORTA">
                                        Orta
                                    </option>

                                    <option value="YUKSEK">
                                        Yüksek
                                    </option>

                                </select>

                            </Field>


                            <Field
                                label="Açıklama"
                                wide
                            >

                <textarea
                    value={
                        form.description
                    }
                    onChange={
                        event =>
                            setForm({
                                ...form,
                                description:
                                event.target.value
                            })
                    }
                    required
                />

                            </Field>


                            <div className="form-actions wide">

                                <button
                                    className="button button-primary"
                                >
                                    Kaydet
                                </button>

                            </div>

                        </form>

                    </Panel>
                )
            }


            <Panel
                title="Blocker listesi"
                description={`${filtered.length} kayıt gösteriliyor.`}
                className="section-space"
                actions={
                    <select
                        className="filter-select"
                        value={
                            filter
                        }
                        onChange={
                            event =>
                                setFilter(
                                    event.target.value
                                )
                        }
                    >

                        <option value="ALL">
                            Tümü
                        </option>

                        <option value="ACIK">
                            Açık
                        </option>

                        <option value="COZULUYOR">
                            Çözülüyor
                        </option>

                        <option value="COZULDU">
                            Çözüldü
                        </option>

                    </select>
                }
            >

                <div className="data-table">

                    <div className="data-table-head blocker-table-grid">

            <span>
              Blocker
            </span>

                        <span>
              Kullanıcı
            </span>

                        <span>
              Task
            </span>

                        <span>
              Öncelik
            </span>

                        <span>
              Durum
            </span>

                        <span />

                    </div>


                    {
                        filtered.map(
                            blocker => (
                                <div
                                    className="data-table-row blocker-table-grid"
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

                                        <small>
                                            {
                                                blocker.description
                                            }
                                        </small>

                                    </div>

                                    <span>
                    #
                                        {
                                            blocker.userId
                                        }
                  </span>

                                    <span>
                    {
                        blocker.taskId
                            ? `#${blocker.taskId}`
                            : '-'
                    }
                  </span>

                                    <PriorityBadge
                                        value={
                                            blocker.priority
                                        }
                                    />


                                    {
                                        canEdit(
                                            blocker
                                        )
                                            ? (
                                                <select
                                                    value={
                                                        blocker.status
                                                    }
                                                    onChange={
                                                        event =>
                                                            handleStatus(
                                                                blocker,
                                                                event.target.value
                                                            )
                                                    }
                                                >

                                                    <option value="ACIK">
                                                        Açık
                                                    </option>

                                                    <option value="COZULUYOR">
                                                        Çözülüyor
                                                    </option>

                                                    <option value="COZULDU">
                                                        Çözüldü
                                                    </option>

                                                </select>
                                            )
                                            : (
                                                <StatusBadge
                                                    value={
                                                        blocker.status
                                                    }
                                                />
                                            )
                                    }


                                    {
                                        canManage
                                            ? (
                                                <button
                                                    className="text-danger"
                                                    onClick={
                                                        () =>
                                                            handleDelete(
                                                                blocker
                                                            )
                                                    }
                                                >
                                                    Sil
                                                </button>
                                            )
                                            : (
                                                <span />
                                            )
                                    }

                                </div>
                            )
                        )
                    }


                    {
                        filtered.length === 0 &&
                        (
                            <div className="panel-empty">
                                Blocker bulunmuyor.
                            </div>
                        )
                    }

                </div>

            </Panel>

        </div>
    )
}


function Field({
                   label,
                   wide,
                   children
               }) {

    return (
        <label
            className={
                wide
                    ? 'form-field wide'
                    : 'form-field'
            }
        >

      <span>
        {label}
      </span>

            {children}

        </label>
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


export default BlockersPage