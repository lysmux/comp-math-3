<script lang="ts">
    import type { IntegralSolution } from '$lib/api/types';
    import AnswerCard from './AnswerCard.svelte';
    import ErrorCard from './ErrorCard.svelte';

    interface Props {
        errorMsg: string | null;
        solution?: IntegralSolution;
    }

    const { errorMsg, solution }: Props = $props();
</script>

<section class="results">
    {#if errorMsg}
        <ErrorCard message={errorMsg} />
    {:else if (solution)}
        <AnswerCard
                iterations={solution.partitions}
                result={solution.result}
        />
    {/if}
</section>

<style lang="scss">
  .results {
    margin-top: 1rem;
  }
</style>

