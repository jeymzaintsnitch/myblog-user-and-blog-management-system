<?php

namespace App\Services;

use App\Exceptions\ApiValidationException;
use Illuminate\Http\Client\PendingRequest;
use Illuminate\Http\Client\Response;
use Illuminate\Support\Facades\Http;

/**
 * One place that talks to the Spring Boot REST API.
 * Controllers call get/post/put/delete and never build URLs themselves.
 */
class MyBlogApi
{
    private function client(): PendingRequest
    {
        return Http::acceptJson()
            ->asJson()
            ->timeout(10)
            ->baseUrl(rtrim(config('services.myblog.url'), '/'));
    }

    /** Remove empty values so ?q=&status_id= is not sent. */
    private function clean(array $query): array
    {
        return array_filter($query, fn ($v) => $v !== null && $v !== '');
    }

    public function get(string $path, array $query = []): mixed
    {
        return $this->handle($this->client()->get($path, $this->clean($query)));
    }

    public function post(string $path, ?array $data = null): mixed
    {
        return $this->handle($this->client()->post($path, $data ?? []));
    }

    public function put(string $path, array $data): mixed
    {
        return $this->handle($this->client()->put($path, $data));
    }

    public function delete(string $path): mixed
    {
        return $this->handle($this->client()->delete($path));
    }

    private function handle(Response $response): mixed
    {
        $status = $response->status();

        if ($status === 204) {
            return null;
        }

        if ($response->successful()) {
            return $response->json();
        }

        if ($status === 404) {
            abort(404, $response->json('message') ?? 'Not found');
        }

        if ($status === 400 || $status === 409) {
            throw new ApiValidationException(
                $response->json('message') ?? 'The request could not be processed',
                $response->json('errors') ?? []
            );
        }

        $response->throw();

        return null;
    }
}
