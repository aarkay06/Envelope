package com.envelope.core.domain

open class DomainException(message: String) : RuntimeException(message)

class InvariantViolationException(message: String) : DomainException(message)
class InsufficientFundsException(message: String) : DomainException(message)
class InvalidCommandException(message: String) : DomainException(message)
