import apiClient from '$lib/api/api';

import { unwrapData } from '$lib/api/utils';
import type { IntegralFunction, IntegralMethod } from '$lib/api/types';
import type { PageLoad } from './$types';

export const ssr = false;

export const load: PageLoad = async () => {
    return {
        methods: apiClient
            .get<IntegralMethod[]>('/integrals/methods')
            .then(unwrapData),
        functions: apiClient
            .get<IntegralFunction[]>('/integrals')
            .then(unwrapData),
    };
};