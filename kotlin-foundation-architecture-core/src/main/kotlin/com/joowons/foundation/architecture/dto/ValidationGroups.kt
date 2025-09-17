package com.joowons.foundation.architecture.dto

interface ValidationGroup

interface CreateValidation : ValidationGroup

interface UpdateValidation : ValidationGroup

interface PartialUpdateValidation : ValidationGroup

interface DeleteValidation : ValidationGroup

interface QueryValidation : ValidationGroup

interface BatchValidation : ValidationGroup