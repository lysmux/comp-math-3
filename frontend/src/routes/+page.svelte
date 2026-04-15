<script lang="ts">
    import { z } from 'zod';
    import { onMount } from 'svelte';
    import functionPlot from 'function-plot';
    import type {PageProps} from './$types';
    import type {
        IntegralFormErrors,
        IntegralFunction,
        IntegralMethod,
        IntegralRequestDraft,
        IntegralSolution,
    } from "$lib/api/types";
    import apiClient from "$lib/api/api";
    import { getApiErrorMessage, toIntegralSolvePayload } from '$lib/api/utils';
    import IntegralConfigPanel from '../components/IntegralConfigPanel.svelte';
    import IntegralResultPanel from '../components/IntegralResultPanel.svelte';
    import IntegralPlotPanel from '../components/IntegralPlotPanel.svelte';

    const { data }: PageProps = $props();

    type PlotLine = { fn: string; color: string; nSamples: number };
    type PlotArea = {
        fn: string;
        range: [number, number];
        closed: true;
        color: string;
        attr: { fill: string; 'fill-opacity': number };
        skipTip: true;
    };
    type PlotDataItem = PlotLine | PlotArea;
    type Theme = 'light' | 'dark';

    const SERVER_UNAVAILABLE_MESSAGE = 'Не удалось загрузить данные с сервера. Проверьте подключение и попробуйте снова.';
    const THEME_STORAGE_KEY = 'theme';

    let request: IntegralRequestDraft = $state({
        function: undefined,
        method: undefined,
        a: -2,
        b: 2,
        eps: 0.001
    });

    const schema = z.object({
        function: z.custom<IntegralFunction>((value): value is IntegralFunction => {
            return typeof value === 'object' && value !== null && 'id' in value;
        }, 'Выберите функцию'),
        method: z.string('Выберите метод'),
        a: z.number('Выберите A'),
        b: z.number('Выберите B'),
        eps: z.float64('Выберите Eps')
    }).refine((values) => values.a <= values.b, {
        message: 'b должно быть больше или равно a',
        path: ['b']
    });

    const parsed = $derived.by(() => schema.safeParse(request));
    const isValid = $derived(parsed.success);
    const errors = $derived((parsed.success ? {} : parsed.error.flatten().fieldErrors) as IntegralFormErrors);

    let functions = $state<IntegralFunction[]>([]);
    let methods = $state<IntegralMethod[]>([]);

    let solution = $state<IntegralSolution | undefined>(undefined);

    let isLoading = $state<boolean>(false);
    let errorMsg = $state<string | null>(null);
    let theme = $state<Theme>('light');

    let plotContainer: HTMLDivElement | undefined = $state();

    function applyTheme(nextTheme: Theme): void {
        theme = nextTheme;
        document.documentElement.dataset.theme = nextTheme;
        localStorage.setItem(THEME_STORAGE_KEY, nextTheme);
    }

    function toggleTheme(): void {
        applyTheme(theme === 'dark' ? 'light' : 'dark');
    }

    onMount(() => {
        const storedTheme = localStorage.getItem(THEME_STORAGE_KEY);
        const preferredTheme: Theme =
            storedTheme === 'dark' || storedTheme === 'light'
                ? storedTheme
                : (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');

        applyTheme(preferredTheme);

        const initData = async (): Promise<void> => {
            try {
                const [fRes, functionMethodsRes] = await Promise.all([
                    data.functions,
                    data.methods
                ]);
                functions = fRes;
                methods = functionMethodsRes;
            } catch (error) {
                errorMsg = getApiErrorMessage(error, SERVER_UNAVAILABLE_MESSAGE);
            }
        };

        void initData();

        const onResize = () => drawPlot();
        window.addEventListener('resize', onResize);

        return () => {
            window.removeEventListener('resize', onResize);
        };
    });

    $effect(() => {
        if (plotContainer && functions.length > 0) {
            drawPlot();
        }
    });

    function drawPlot(): void {
        if (!plotContainer) return;

        plotContainer.innerHTML = ''

        try {
            const plotData: PlotDataItem[] = [];

            if (request.function) {
                plotData.push({ fn: request.function.func, color: '#0f766e', nSamples: 10000 });
                const start = Math.min(request.a ?? 0, request.b ?? 0);
                const end = Math.max(request.a ?? 0, request.b ?? 0);
                plotData.push({
                    fn: request.function.func,      // Используем ту же функцию
                    range: [start, end], // Ограничиваем область по X
                    closed: true,        // Замыкаем путь к оси X
                    color: 'rgba(15, 118, 110, 0.22)', // Цвет заливки
                    attr: {
                        fill: 'rgba(15, 118, 110, 0.22)',
                        'fill-opacity': 1 // Явно фиксируем непрозрачность заливки
                    },
                    skipTip: true        // Чтобы не мешало подсказкам при наведении
                });
            }

            const { width, height } = plotContainer.getBoundingClientRect();
            const plotWidth = Math.max(320, Math.floor(width));
            const plotHeight = Math.max(320, Math.floor(height));

            functionPlot({
                target: plotContainer,
                width: plotWidth,
                height: plotHeight,
                grid: true,
                xAxis: { domain: [-12, 12] },
                yAxis: { domain: [-12, 12] },
                data: plotData
            });
        } catch (error) {
            console.error(error);
        }
    }

    async function handleSubmit(): Promise<void> {
        if (!request.function || !isValid) return;
        const payload = toIntegralSolvePayload(request);
        if (!payload) return;

        isLoading = true;
        errorMsg = null;

        try {
            const response = await apiClient.post<IntegralSolution>(`/integrals/${request.function.id}/solve`, payload);
            solution = response.data;
        } catch (error) {
            errorMsg = getApiErrorMessage(error);
        } finally {
            isLoading = false;
        }
    }
</script>

<div class="app-shell">
    <main class="content">
        <IntegralPlotPanel bind:plotContainer />
    </main>

    <aside class="sidebar">
        <header class="sidebar-header">
            <div class="header-row">
                <h1>Интегрирование</h1>
                <button class="theme-toggle" type="button" onclick={toggleTheme}>
                    {theme === 'dark' ? 'Светлая тема' : 'Темная тема'}
                </button>
            </div>
        </header>

        <div class="config-scroll">
            <IntegralConfigPanel bind:request {functions} {methods} {errors} />
        </div>

        <button class="primary-btn" onclick={handleSubmit} disabled={isLoading || !isValid}>
            {#if isLoading} <span class="spinner"></span> {/if}
            <span>{isLoading ? 'Вычисляем...' : 'Вычислить'}</span>
        </button>

        <IntegralResultPanel {errorMsg} {solution} />
    </aside>
</div>

<style lang="scss">
  .app-shell {
    display: flex;
    min-height: 100vh;
    width: 100%;
    max-width: 1440px;
    margin: 0 auto;
    padding: 1.5rem;
    gap: 1.25rem;
    align-items: stretch;
  }

  /* Sidebar */
  .sidebar {
    width: 390px;
    min-width: 350px;
    background: var(--bg-surface);
    border: 1px solid var(--border-default);
    border-radius: var(--radius-lg);
    box-shadow: var(--shadow-sm);
    display: flex;
    flex-direction: column;
    padding: 1.4rem;
    overflow: hidden;
    gap: 0.9rem;
  }

  .sidebar-header {
    display: flex;
    flex-direction: column;
    gap: 0.5rem;
  }

  .header-row {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 0.75rem;
  }

  h1 {
    font-size: 1.2rem;
    line-height: 1.2;
  }

  .theme-toggle {
    border: 1px solid var(--border-default);
    background: var(--bg-soft);
    color: var(--text-primary);
    border-radius: 999px;
    padding: 0.35rem 0.65rem;
    font-size: 0.78rem;
    font-weight: 600;
    cursor: pointer;
    transition: background 0.2s ease, border-color 0.2s ease;
  }

  .theme-toggle:hover {
    border-color: var(--accent);
    background: var(--accent-soft);
  }

  .config-scroll {
    overflow-y: auto;
    padding: 0.4rem;
    border-radius: var(--radius-md);
    background: var(--bg-soft);
    border: 1px solid var(--border-default);
  }

  .primary-btn {
    width: 100%;
    min-height: 48px;
    background: linear-gradient(135deg, var(--accent), var(--accent-strong));
    color: white;
    border: none;
    padding: 0.8rem 1rem;
    border-radius: 12px;
    font-weight: 700;
    cursor: pointer;
    margin-top: 0.35rem;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 0.5rem;
    transition: transform 0.18s ease, box-shadow 0.18s ease, opacity 0.18s ease;
    box-shadow: 0 12px 28px rgba(79, 70, 229, 0.28);
  }

  .primary-btn:hover {
    transform: translateY(-1px);
    box-shadow: 0 14px 28px rgba(79, 70, 229, 0.35);
  }

  .primary-btn:disabled {
    cursor: not-allowed;
    opacity: 0.7;
    box-shadow: none;
  }

  /* Content */
  .content {
    flex: 1;
    min-width: 320px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 0;
  }

  .spinner { width: 14px; height: 14px; border: 2px solid rgba(255,255,255,0.3); border-top-color: white; border-radius: 50%; animation: spin 0.8s linear infinite; }
  @keyframes spin { to { transform: rotate(360deg); } }

  @media (max-width: 1024px) {
    .app-shell {
      flex-direction: column-reverse;
      padding: 0.8rem;
      gap: 0.8rem;
    }

    .sidebar {
      width: 100%;
      min-width: 0;
      max-height: none;
    }

    .content {
      min-width: 0;
    }
  }
</style>