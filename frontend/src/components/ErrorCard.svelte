<script lang="ts">
	interface Props {
		message: string;
	}

	const { message }: Props = $props();
</script>

<div class="error-block">
	<p class="title">Ошибка</p>
	<p>{message}</p>
</div>

<style lang="scss">
  .error-block {
	padding: 0.75rem 0.9rem;
	color: var(--error-text);
	border: 1px solid var(--error-border);
	border-radius: var(--radius-md);
	background: var(--error-bg);
  }

  .title {
	font-size: 0.95rem;
    font-weight: 700;
	margin-bottom: 0.2rem;
  }

  p {
	margin: 0;
    line-height: 1.35;
    font-size: 0.92rem;
  }
</style>

