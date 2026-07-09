package no.kantega.tasksdemo.plugins

/** Thrown by repositories when a requested entity does not exist. Mapped to 404 by StatusPages. */
class NotFoundException(message: String) : RuntimeException(message)
