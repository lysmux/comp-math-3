<script lang="ts">
    import { METHODS } from '$lib/i18n/alias';
    import type { IntegralFormErrors, IntegralFunction, IntegralMethod, IntegralRequestDraft } from '$lib/api/types';

    interface Props {
        request: IntegralRequestDraft;
        functions: IntegralFunction[];
        methods: IntegralMethod[];
        errors: IntegralFormErrors;
    }

    let {
        request = $bindable(),
        functions,
        methods,
        errors
    }: Props = $props();
</script>

<section>
    <h3 class="section-title">Функция</h3>
    <div class="selection-list">
        {#each functions as func}
            <button class="choice-card" class:selected={request.function === func} onclick={() => request.function = func}>
                <span class="formula">{func.view}</span>
            </button>
        {/each}
    </div>
    {#if errors.function}
        <p class="error">{errors.function[0]}</p>
    {/if}
</section>

<section>
    <h3 class="section-title">Метод</h3>
    <div class="custom-select-wrapper">
        <select bind:value={request.method} class="styled-select">
            {#each methods as method}
                <option value={method.name}>{METHODS[method.name] ?? method.name}</option>
            {/each}
        </select>
    </div>
    {#if errors.method}
        <p class="error">{errors.method[0]}</p>
    {/if}
</section>

<section>
    <h3 class="section-title">Параметры</h3>
    <div class="grid-inputs">
        <div class="input">
            <div class="input-box">
                <span>a</span>
                <input type="number" step="0.1" bind:value={request.a}>
            </div>
            {#if errors.a}
                <p class="error">{errors.a[0]}</p>
            {/if}
        </div>
        <div class="input">
            <div class="input-box">
                <span>b</span>
                <input type="number" step="0.1" bind:value={request.b}>
            </div>
            {#if errors.b}
                <p class="error">{errors.b[0]}</p>
            {/if}
        </div>
        <div class="input wide">
            <div class="input-box">
                <span>e (точность)</span>
                <input type="number" step="0.000001" bind:value={request.eps}>
            </div>
            {#if errors.eps}
                <p class="error">{errors.eps[0]}</p>
            {/if}
        </div>
    </div>
</section>

<style lang="scss">
  section {
    margin-bottom: 1rem;
    padding: 1rem;
    background: var(--bg-surface);
    border: 1px solid var(--border-default);
    border-radius: var(--radius-md);
    box-shadow: inset 0 0 0 1px color-mix(in srgb, var(--bg-soft) 70%, transparent);
  }

  .section-title {
    display: block;
    font-size: 0.72rem;
    text-transform: uppercase;
    font-weight: 700;
    color: var(--text-muted);
    margin-bottom: 0.8rem;
    letter-spacing: 0.07em;
  }

  .choice-card {
    text-align: left;
    padding: 0.65rem 0.75rem;
    border: 1px solid var(--border-default);
    border-radius: 10px;
    background: var(--bg-soft);
    cursor: pointer;
    width: 100%;
    margin-bottom: 0.5rem;
    transition: border-color 0.18s ease, transform 0.18s ease, background 0.18s ease;
  }

  .choice-card:hover {
    border-color: var(--border-strong);
    transform: translateY(-1px);
  }

  .choice-card.selected {
    border-color: var(--accent);
    background: var(--accent-soft);
    box-shadow: inset 0 0 0 1px rgba(79, 70, 229, 0.15);
  }

  .formula {
    font-family: 'Times New Roman', serif;
    font-size: 1rem;
    color: var(--text-primary);
  }

  .custom-select-wrapper {
    position: relative;
    width: 100%;
  }

  .custom-select-wrapper::after {
    content: '';
    position: absolute;
    right: 0.75rem;
    top: 50%;
    transform: translateY(-50%);
    width: 0.6rem;
    height: 0.38rem;
    background-color: #7c8ab2;
    clip-path: polygon(100% 0%, 0 0%, 50% 100%);
    pointer-events: none;
  }

  .styled-select {
    width: 100%;
    min-height: 46px;
    padding: 0.55rem 2rem 0.55rem 0.75rem;
    border-radius: 10px;
    border: 1px solid var(--border-default);
    background: var(--bg-soft);
    font-weight: 600;
    font-size: 0.9rem;
    color: var(--text-primary);
    appearance: none;
    cursor: pointer;
    transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
  }

  .styled-select:focus {
    border-color: var(--accent);
    background: var(--bg-surface);
    box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.12);
    outline: none;
  }

  .grid-inputs {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 0.7rem;
  }

  .wide {
    grid-column: 1 / -1;
  }

  .input-box {
    background: var(--bg-soft);
    border: 1px solid var(--border-default);
    border-radius: 10px;
    padding: 0.58rem 0.7rem;
    transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
  }

  .input-box:focus-within {
    border-color: var(--accent);
    background: var(--bg-surface);
    box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.12);
  }

  .input-box span {
    font-size: 0.65rem;
    font-weight: 700;
    color: var(--text-muted);
    text-transform: uppercase;
    letter-spacing: 0.04em;
  }

  .input-box input {
    border: none;
    background: transparent;
    font-weight: 600;
    width: 100%;
    outline: none;
    font-size: 0.92rem;
    margin-top: 0.15rem;
    color: var(--text-primary);
  }

  .error {
    color: var(--error-text);
    font-size: 0.82rem;
    margin-top: 0.45rem;
    line-height: 1.3;
  }
</style>

