import {
    useEffect,
    useMemo,
    useState
} from 'react'

import {
    Plus,
    X,
    MessageSquare,
    History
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
    createTask,
    createTaskComment,
    deleteTask,
    getTaskComments,
    getTaskHistory,
    getWorkspaceTasks,
    updateTaskStatus
} from '../services/api'


function TasksPage() {

    const {
        user
    } = useAuth()

    const {
        selectedWorkspace
    } = useWorkspace()

    const [
        tasks,
        setTasks
    ] = useState([])

    const [
        selectedTask,
        setSelectedTask
    ] = useState(null)

    const [
        comments,
        setComments
    ] = useState([])

    const [
        history,
        setHistory
    ] = useState([])

    const [
        onlyMine,
        setOnlyMine
    ] = useState(false)

    const [
        createOpen,
        setCreateOpen
    ] = useState(false)

    const [
        error,
        setError
    ] = useState('')

    const [
        commentText,
        setCommentText
    ] = useState('')

    const [
        form,
        setForm
    ] = useState({
        title: '',
        description: '',
        assignedUserId: '',
        priority: 'MEDIUM',
        deadline: ''
    })


    const canManage =
        user?.role === 'YONETICI' ||
        user?.role === 'TAKIM_LIDERI'


    useEffect(() => {

        if (selectedWorkspace) {
            loadTasks()
        } else {
            setTasks([])
        }

        setSelectedTask(null)

    }, [
        selectedWorkspace?.id
    ])


    async function loadTasks() {

        try {

            const data =
                await getWorkspaceTasks(
                    selectedWorkspace.id
                )

            setTasks(
                data || []
            )

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    const visibleTasks =
        useMemo(
            () =>
                tasks.filter(
                    task =>
                        !onlyMine ||
                        task.assignedUserId ===
                        user.id
                ),
            [
                tasks,
                onlyMine,
                user?.id
            ]
        )


    const columns = [
        {
            status: 'TODO',
            title: 'Bekleyen'
        },
        {
            status: 'IN_PROGRESS',
            title: 'Devam Eden'
        },
        {
            status: 'DONE',
            title: 'Tamamlanan'
        }
    ]


    async function handleCreate(
        event
    ) {

        event.preventDefault()
        setError('')

        try {

            await createTask({
                title:
                form.title,

                description:
                form.description,

                workspaceId:
                selectedWorkspace.id,

                assignedUserId:
                    Number(
                        form.assignedUserId
                    ),

                priority:
                form.priority,

                deadline:
                    form.deadline || null
            })

            setForm({
                title: '',
                description: '',
                assignedUserId: '',
                priority: 'MEDIUM',
                deadline: ''
            })

            setCreateOpen(false)

            await loadTasks()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleStatus(
        task,
        newStatus
    ) {

        try {

            const updated =
                await updateTaskStatus(
                    task.id,
                    newStatus
                )

            setTasks(
                current =>
                    current.map(
                        item =>
                            item.id ===
                            updated.id
                                ? updated
                                : item
                    )
            )

            if (
                selectedTask?.id ===
                updated.id
            ) {
                setSelectedTask(
                    updated
                )
            }

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function openTask(
        task
    ) {

        setSelectedTask(task)

        try {

            const [
                commentData,
                historyData
            ] =
                await Promise.all([
                    getTaskComments(
                        task.id
                    ),

                    getTaskHistory(
                        task.id
                    )
                ])

            setComments(
                commentData || []
            )

            setHistory(
                historyData || []
            )

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleComment(
        event
    ) {

        event.preventDefault()

        if (
            !commentText.trim()
        ) {
            return
        }

        try {

            await createTaskComment(
                selectedTask.id,
                commentText
            )

            setCommentText('')

            const data =
                await getTaskComments(
                    selectedTask.id
                )

            setComments(
                data || []
            )

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    async function handleDelete() {

        if (
            !window.confirm(
                'Görev silinsin mi?'
            )
        ) {
            return
        }

        try {

            await deleteTask(
                selectedTask.id
            )

            setSelectedTask(null)

            await loadTasks()

        } catch (err) {

            setError(
                err.message
            )
        }
    }


    function canChangeTask(
        task
    ) {

        return (
            canManage ||
            task.assignedUserId ===
            user.id
        )
    }


    function formatDate(
        date
    ) {

        if (!date) {
            return 'Tarih yok'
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

                <h2>
                    Workspace seçilmedi
                </h2>

                <p>
                    Görevleri görmek için
                    workspace seç.
                </p>

            </div>
        )
    }


    return (
        <div>

            <PageHeader
                kicker="GÖREV YÖNETİMİ"
                title="Görevler"
                description={`${selectedWorkspace.name} içindeki ekip işlerini takip et.`}
                actions={
                    <div className="inline-actions">

                        <label className="switch-label">

                            <input
                                type="checkbox"
                                checked={
                                    onlyMine
                                }
                                onChange={
                                    event =>
                                        setOnlyMine(
                                            event.target.checked
                                        )
                                }
                            />

                            Bana atanmış
                        </label>

                        {
                            canManage &&
                            (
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

                                    Yeni görev
                                </button>
                            )
                        }

                    </div>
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
                        title="Yeni görev"
                        description="Workspace üyesine yeni iş ata."
                        className="section-space"
                    >

                        <form
                            className="form-grid task-create-form"
                            onSubmit={
                                handleCreate
                            }
                        >

                            <Field
                                label="Görev başlığı"
                            >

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


                            <Field
                                label="Kullanıcı ID"
                            >

                                <input
                                    type="number"
                                    min="1"
                                    value={
                                        form.assignedUserId
                                    }
                                    onChange={
                                        event =>
                                            setForm({
                                                ...form,
                                                assignedUserId:
                                                event.target.value
                                            })
                                    }
                                    required
                                />

                            </Field>


                            <Field
                                label="Öncelik"
                            >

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

                                    <option value="LOW">
                                        Düşük
                                    </option>

                                    <option value="MEDIUM">
                                        Orta
                                    </option>

                                    <option value="HIGH">
                                        Yüksek
                                    </option>

                                </select>

                            </Field>


                            <Field
                                label="Deadline"
                            >

                                <input
                                    type="date"
                                    value={
                                        form.deadline
                                    }
                                    onChange={
                                        event =>
                                            setForm({
                                                ...form,
                                                deadline:
                                                event.target.value
                                            })
                                    }
                                />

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
                />

                            </Field>


                            <div className="form-actions wide">

                                <button
                                    type="button"
                                    className="button button-secondary"
                                    onClick={
                                        () =>
                                            setCreateOpen(
                                                false
                                            )
                                    }
                                >
                                    Vazgeç
                                </button>

                                <button
                                    className="button button-primary"
                                >
                                    Görevi oluştur
                                </button>

                            </div>

                        </form>

                    </Panel>
                )
            }


            <div className="kanban-board">

                {
                    columns.map(
                        column => {

                            const columnTasks =
                                visibleTasks.filter(
                                    task =>
                                        task.status ===
                                        column.status
                                )

                            return (
                                <section
                                    className="kanban-column"
                                    key={
                                        column.status
                                    }
                                >

                                    <div className="kanban-column-header">

                                        <div>

                      <span
                          className={
                              `kanban-status-dot ${column.status}`
                          }
                      />

                                            <strong>
                                                {column.title}
                                            </strong>

                                        </div>

                                        <span>
                      {columnTasks.length}
                    </span>

                                    </div>


                                    <div className="kanban-items">

                                        {
                                            columnTasks.map(
                                                task => (
                                                    <article
                                                        className="kanban-task"
                                                        key={
                                                            task.id
                                                        }
                                                    >

                                                        <button
                                                            className="kanban-task-open"
                                                            onClick={
                                                                () =>
                                                                    openTask(
                                                                        task
                                                                    )
                                                            }
                                                        >

                                                            <div className="kanban-task-top">

                                                                <PriorityBadge
                                                                    value={
                                                                        task.priority
                                                                    }
                                                                />

                                                                <span>
                                  #{task.id}
                                </span>

                                                            </div>

                                                            <h3>
                                                                {task.title}
                                                            </h3>

                                                            <p>
                                                                {
                                                                    task.description ||
                                                                    'Açıklama yok'
                                                                }
                                                            </p>

                                                            <div className="kanban-task-meta">

                                <span>
                                  Kullanıcı #
                                    {
                                        task.assignedUserId
                                    }
                                </span>

                                                                <span>
                                  {
                                      formatDate(
                                          task.deadline
                                      )
                                  }
                                </span>

                                                            </div>

                                                        </button>


                                                        {
                                                            canChangeTask(
                                                                task
                                                            ) &&
                                                            (
                                                                <select
                                                                    className="kanban-status-select"
                                                                    value={
                                                                        task.status
                                                                    }
                                                                    onChange={
                                                                        event =>
                                                                            handleStatus(
                                                                                task,
                                                                                event.target.value
                                                                            )
                                                                    }
                                                                >

                                                                    <option value="TODO">
                                                                        Bekleyen
                                                                    </option>

                                                                    <option value="IN_PROGRESS">
                                                                        Devam eden
                                                                    </option>

                                                                    <option value="DONE">
                                                                        Tamamlanan
                                                                    </option>

                                                                </select>
                                                            )
                                                        }

                                                    </article>
                                                )
                                            )
                                        }


                                        {
                                            columnTasks.length === 0 &&
                                            (
                                                <div className="kanban-empty">
                                                    Görev yok
                                                </div>
                                            )
                                        }

                                    </div>

                                </section>
                            )
                        }
                    )
                }

            </div>


            {
                selectedTask &&
                (
                    <div
                        className="drawer-backdrop"
                        onMouseDown={
                            () =>
                                setSelectedTask(
                                    null
                                )
                        }
                    >

                        <aside
                            className="drawer"
                            onMouseDown={
                                event =>
                                    event.stopPropagation()
                            }
                        >

                            <div className="drawer-header">

                                <div>

                  <span>
                    GÖREV #
                      {
                          selectedTask.id
                      }
                  </span>

                                    <h2>
                                        {
                                            selectedTask.title
                                        }
                                    </h2>

                                </div>

                                <button
                                    className="icon-button"
                                    onClick={
                                        () =>
                                            setSelectedTask(
                                                null
                                            )
                                    }
                                >
                                    <X size={18} />
                                </button>

                            </div>


                            <div className="drawer-meta">

                                <div>

                  <span>
                    Durum
                  </span>

                                    <strong>
                                        {
                                            selectedTask.status
                                        }
                                    </strong>

                                </div>

                                <div>

                  <span>
                    Öncelik
                  </span>

                                    <strong>
                                        {
                                            selectedTask.priority
                                        }
                                    </strong>

                                </div>

                                <div>

                  <span>
                    Atanan
                  </span>

                                    <strong>
                                        #
                                        {
                                            selectedTask.assignedUserId
                                        }
                                    </strong>

                                </div>

                            </div>


                            <div className="drawer-description">

                                {
                                    selectedTask.description ||
                                    'Görev açıklaması bulunmuyor.'
                                }

                            </div>


                            <div className="drawer-section">

                                <div className="drawer-section-title">

                                    <MessageSquare
                                        size={16}
                                    />

                                    Yorumlar

                                </div>


                                <div className="comments">

                                    {
                                        comments.map(
                                            comment => (
                                                <div
                                                    className="comment"
                                                    key={
                                                        comment.id
                                                    }
                                                >

                          <span className="comment-avatar">
                            {
                                comment.userId
                            }
                          </span>

                                                    <div>

                                                        <strong>
                                                            Kullanıcı #
                                                            {
                                                                comment.userId
                                                            }
                                                        </strong>

                                                        <p>
                                                            {
                                                                comment.content
                                                            }
                                                        </p>

                                                    </div>

                                                </div>
                                            )
                                        )
                                    }


                                    {
                                        comments.length === 0 &&
                                        (
                                            <div className="panel-empty">
                                                Yorum bulunmuyor.
                                            </div>
                                        )
                                    }

                                </div>


                                <form
                                    className="comment-input"
                                    onSubmit={
                                        handleComment
                                    }
                                >

                                    <input
                                        placeholder="Yorum yaz..."
                                        value={
                                            commentText
                                        }
                                        onChange={
                                            event =>
                                                setCommentText(
                                                    event.target.value
                                                )
                                        }
                                    />

                                    <button
                                        className="button button-primary"
                                    >
                                        Gönder
                                    </button>

                                </form>

                            </div>


                            <div className="drawer-section">

                                <div className="drawer-section-title">

                                    <History
                                        size={16}
                                    />

                                    Durum geçmişi

                                </div>


                                <div className="history">

                                    {
                                        history.map(
                                            item => (
                                                <div
                                                    className="history-row"
                                                    key={
                                                        item.id
                                                    }
                                                >

                                                    <span className="history-line-dot" />

                                                    <div>

                                                        <strong>
                                                            {
                                                                item.oldStatus ||
                                                                'Başlangıç'
                                                            }

                                                            {' → '}

                                                            {
                                                                item.newStatus
                                                            }
                                                        </strong>

                                                        <span>
                              Kullanıcı #
                                                            {
                                                                item.changedByUserId
                                                            }
                            </span>

                                                    </div>

                                                </div>
                                            )
                                        )
                                    }

                                </div>

                            </div>


                            {
                                canManage &&
                                (
                                    <div className="drawer-footer">

                                        <button
                                            className="button button-danger"
                                            onClick={
                                                handleDelete
                                            }
                                        >
                                            Görevi sil
                                        </button>

                                    </div>
                                )
                            }

                        </aside>

                    </div>
                )
            }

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


export default TasksPage