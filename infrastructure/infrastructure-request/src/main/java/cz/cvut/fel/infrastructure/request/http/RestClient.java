package cz.cvut.fel.infrastructure.request.http;

import cz.cvut.fel.infrastructure.request.auth.InternalTokenProvider;
import cz.cvut.fel.infrastructure.request.response.ServiceResponse;
import java.util.List;

/**
 * Factory for executing internal HTTP requests between microservices using RestTemplate.
 * <p>
 * All requests are authenticated using a bearer token provided by {@link InternalTokenProvider}.
 * Responses are expected to follow the {@link ServiceResponse} wrapper format.
 * </p>
 */
public interface RestClient {

    /**
     * Send a GET request and return a single typed response.
     *
     * @param url the endpoint to call
     * @param responseClass expected response body type
     * @return wrapped response with data and metadata
     */
    <T> ServiceResponse<T> get(String url, Class<T> responseClass);

    /**
     * Send a GET request and return a list of typed responses.
     *
     * @param url the endpoint to call
     * @param elementType expected class of list elements
     * @return wrapped response with a list of results
     */
    <T> ServiceResponse<List<T>> getList(String url, Class<T> elementType);

    /**
     * Send a POST request with a body and return a typed response.
     *
     * @param url the endpoint to call
     * @param body request body
     * @param responseClass expected response body type
     * @return wrapped response
     */
    <T> ServiceResponse<T> post(String url, Object body, Class<T> responseClass);

    /**
     * Send a PUT request with a body and return a typed response.
     *
     * @param url the endpoint to call
     * @param body request body
     * @param responseClass expected response body type
     * @return wrapped response
     */
    <T> ServiceResponse<T> put(String url, Object body, Class<T> responseClass);

    // TODO comment
    <T> ServiceResponse<T> patch(String url, Object body, Class<T> responseClass);

    /**
     * Send a DELETE request to the given URL.
     *
     * @param url endpoint to call
     */
    void delete(String url);
}
