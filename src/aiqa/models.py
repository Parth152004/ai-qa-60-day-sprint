from pydantic_core.core_schema import model_field
from datetime import datetime
from typing import Literal
from pydantic import BaseModel, Field, field_validator, ValidationError, model_validator
from enum import Enum

class Category(str, Enum):
    BUG = 'bug'
    FEATURE = 'feature'
    QUESTION = 'question'

class Ticket(BaseModel):
    id : int
    title : str
    body : str
    priority : Literal["high","low","medium"]
    category : Category
    created_at : datetime = Field(default_factory=datetime.now)

    @field_validator("title")
    @classmethod
    def clean_title(cls, v:str) -> str:
        v = v.strip()
        if not v :
            raise ValueError("Title must not be empty")
        if len(v) > 120:
            raise ValueError("title must be 120 character or less")
        return v 

class LLMClassification(BaseModel):
    label : str
    confidence : float = Field(ge=0, le=1)
    reasoning : str

    @model_validator(mode="after")
    def unknown_needs_low_confidance(self):
        if self.label == 'unknown' and self.confidence > 0.5:
            raise ValueError("label 'unknown' cannot have confidance above 0.5")
        return self

