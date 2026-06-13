/**
 * @module apiClient
 * @description Low-level HTTP client wrapping the Fetch API.
 * All service modules use this client for consistent error handling and base URL resolution.
 *
 * The base URL is read from the VITE_API_BASE_URL environment variable.
 * When running behind the Vite dev-server proxy or nginx, it defaults to '' (empty string)
 * so that requests are relative and the proxy handles routing.
 */

const BASE_URL: string = import.meta.env.VITE_API_BASE_URL || '';

/**
 * Generic error class for API failures.
 */
export class ApiError extends Error {
  constructor(
    public status: number,
    public statusText: string,
    message?: string,
  ) {
    super(message || `API Error: ${status} ${statusText}`);
    this.name = 'ApiError';
  }
}

/**
 * Internal helper that handles response parsing and error extraction.
 */
async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    let message: string | undefined;
    try {
      const body = await response.json();
      message = body.message || body.error || JSON.stringify(body);
    } catch {
      message = response.statusText;
    }
    throw new ApiError(response.status, response.statusText, message);
  }

  // 204 No Content — nothing to parse
  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

/**
 * Perform a GET request.
 * @param url - Relative URL path (e.g. `/api/geofences`).
 * @returns Parsed JSON response of type T.
 */
export async function get<T>(url: string): Promise<T> {
  const response = await fetch(`${BASE_URL}${url}`, {
    method: 'GET',
    headers: { 'Content-Type': 'application/json' },
  });
  return handleResponse<T>(response);
}

/**
 * Perform a POST request.
 * @param url  - Relative URL path.
 * @param body - Request payload (will be JSON-serialized).
 * @returns Parsed JSON response of type T.
 */
export async function post<T>(url: string, body: unknown): Promise<T> {
  const response = await fetch(`${BASE_URL}${url}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  });
  return handleResponse<T>(response);
}

/**
 * Perform a DELETE request.
 * @param url - Relative URL path.
 */
export async function del(url: string): Promise<void> {
  const response = await fetch(`${BASE_URL}${url}`, {
    method: 'DELETE',
    headers: { 'Content-Type': 'application/json' },
  });
  if (!response.ok) {
    throw new ApiError(response.status, response.statusText);
  }
}
