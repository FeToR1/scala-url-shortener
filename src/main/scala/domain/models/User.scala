package domain.models

import domain.traits.*
import zio.*

import java.time.Instant

final case class User(
    email: String,
    password: String,
    createdAt: Instant,
    updatedAt: Instant
) extends BaseEntity 


