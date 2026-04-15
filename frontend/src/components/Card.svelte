<script lang="ts">
    import { slide } from 'svelte/transition';
    import type {Snippet} from "svelte";

    type variant = 'error' | 'success'

    interface Props {
        header: Snippet;
        body: Snippet;
        variant: variant;
    }

    const {
        header,
        body,
        variant,
    }: Props = $props();


</script>

<div class="card {variant}" in:slide>
    <div class="header">
        {@render header()}
    </div>
    <div class="body">
        {@render body()}
    </div>
</div>

<style lang="scss">
  .card {
    width: 100%;
    padding: 0.9rem 1rem;
    border-radius: var(--radius-md);
    display: flex;
    gap: 0.7rem;
    box-shadow: var(--shadow-sm);
  }

  .success {
    background: var(--success-bg);
    border: 1px solid var(--success-border);
    flex-direction: column;
    color: var(--success-text);
  }

  .error {
    background: var(--error-bg);
    border: 1px solid var(--error-border);
    color: var(--error-text);
    align-items: center;
  }

  .header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 0.25rem;
  }

  .body {
    width: 100%;
  }
</style>