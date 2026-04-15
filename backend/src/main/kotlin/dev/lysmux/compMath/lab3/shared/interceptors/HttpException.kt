package dev.lysmux.compMath.lab3.shared.interceptors

class ValidationException(message: String) : RuntimeException(message)

class EntityNotFoundException(message: String) : RuntimeException(message)