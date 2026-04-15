import axios from 'axios';
import type { AxiosResponse } from 'axios';

import type { IntegralApiError, IntegralRequestDraft, IntegralSolvePayload } from './types';

const UNKNOWN_ERROR_MESSAGE = 'Не удалось выполнить запрос';
const NETWORK_ERROR_MESSAGE = 'Не удалось связаться с сервером. Проверьте подключение и попробуйте снова.';
const TIMEOUT_ERROR_MESSAGE = 'Сервер долго не отвечает. Попробуйте еще раз через пару секунд.';
const SERVER_ERROR_MESSAGE = 'На сервере произошла ошибка. Попробуйте снова позже.';

export const unwrapData = <T>(response: AxiosResponse<T>): T => response.data;

export function getApiErrorMessage(error: unknown, fallback = UNKNOWN_ERROR_MESSAGE): string {
    if (axios.isAxiosError<IntegralApiError>(error)) {
        const backendMessage = error.response?.data?.message;
        if (backendMessage) {
            return backendMessage;
        }

        if (error.code === 'ECONNABORTED') {
            return TIMEOUT_ERROR_MESSAGE;
        }

        if (!error.response) {
            return NETWORK_ERROR_MESSAGE;
        }

        if (error.response.status >= 500) {
            return SERVER_ERROR_MESSAGE;
        }

        return fallback;
    }

    if (error instanceof Error) {
        return error.message;
    }

    return fallback;
}

export function toIntegralSolvePayload(draft: IntegralRequestDraft): IntegralSolvePayload | null {
    if (draft.a === undefined || draft.b === undefined || draft.eps === undefined || !draft.method) {
        return null;
    }

    return {
        a: draft.a,
        b: draft.b,
        eps: draft.eps,
        method: draft.method
    };
}

