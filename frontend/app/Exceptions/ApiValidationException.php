<?php

namespace App\Exceptions;

use Exception;
use Illuminate\Http\Request;
use Illuminate\Http\RedirectResponse;

/**
 * Thrown when the Spring Boot API answers 400 (validation) or 409 (duplicate email).
 * It sends the user back to the form with the typed values and the error under each field.
 */
class ApiValidationException extends Exception
{
    /** @param array<string,string> $errors field => message from the API */
    public function __construct(string $message, private array $errors = [])
    {
        parent::__construct($message);
    }

    public function render(Request $request): RedirectResponse
    {
        $redirect = back()->withInput();

        if ($this->errors === []) {
            return $redirect->with('error', $this->getMessage());
        }

        return $redirect->withErrors($this->errors);
    }
}
