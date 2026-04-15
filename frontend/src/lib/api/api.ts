import axios from "axios";
import { env } from '$env/dynamic/public';

const apiClient = axios.create({
    baseURL: env.PUBLIC_API_URL
});


export default apiClient;