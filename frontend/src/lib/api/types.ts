export interface IntegralMethod {
    name: string;
}

export type Method = IntegralMethod;

export interface IntegralFunction {
    id: number;
    func: string;
    view: string;
}

export interface IntegralSolvePayload {
    a: number;
    b: number;
    eps: number;
    method: string;
}

export type IntegralSolveRequest = IntegralSolvePayload;

export type IntegralRequestDraft = Partial<IntegralSolvePayload & { function: IntegralFunction }>;
export type IntegralFormField = 'function' | 'method' | 'a' | 'b' | 'eps';
export type IntegralFormErrors = Partial<Record<IntegralFormField, string[]>>;

export interface IntegralSolution {
    result: number;
    partitions: number;
}

export interface IntegralApiError {
    status: string;
    message: string;
}

export type ApiError = IntegralApiError;
