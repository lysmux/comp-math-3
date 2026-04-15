<script lang="ts">
    interface Props {
        iterations: number;
        result: number;
    }

    const {
        iterations,
        result,
    }: Props = $props();
</script>

<div class="result-block">
    <p><strong>Результат:</strong> {result}</p>
    <p><strong>Делений:</strong> {iterations}</p>
</div>

<style lang="scss">
  .result-block {
    padding: 0.75rem 0.9rem;
    color: var(--text-primary);
    border: 1px solid var(--border-default);
    border-radius: var(--radius-md);
    background: var(--bg-surface);
  }

  p {
    margin: 0.2rem 0;
  }
</style>