<script lang="ts">
    import '../app.scss';
    import favicon from '$lib/assets/favicon.ico';

    let { children } = $props();
</script>

<svelte:head>
    <link rel="icon" href={favicon} />
    <title>Вычмат 2</title>
</svelte:head>

{@render children()}
