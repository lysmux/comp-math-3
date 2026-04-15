<script lang="ts">
    interface Props {
        plotContainer?: HTMLDivElement;
    }

    let { plotContainer = $bindable() }: Props = $props();
</script>

<div class="viz-card">
    <div class="plot-wrapper" bind:this={plotContainer}></div>
</div>

<style lang="scss">
  .viz-card {
    background: transparent;
    padding: 0;
    border-radius: var(--radius-md);
    box-shadow: none;
    border: none;
    width: min(84vh, 920px);
    height: min(84vh, 920px);
    display: flex;
    align-items: stretch;
    justify-content: stretch;
  }

  .plot-wrapper {
    width: 100%;
    height: 100%;
    border-radius: 12px;
    overflow: hidden;
    background: var(--bg-surface);
    border: none;
    display: flex;
    align-items: stretch;
    justify-content: stretch;
  }

  @media (max-width: 1024px) {
    .viz-card {
      width: 100%;
      height: min(62vh, 700px);
    }

    .plot-wrapper {
      height: 100%;
    }
  }
</style>

