import pytest
from typing import Self
from datetime import datetime
from pydantic import BaseModel, PositiveInt, field_validator, Field, model_validator 
from pydantic import ValidationError

# example one 
class User(BaseModel):
    id: int
    name: str = 'parth patel'
external_data = {
    'id':123
}
user = User(**external_data)
print(user)
print(user.model_dump())

# example 2
class Ticket(BaseModel):
    title : str
    priority : int

t = Ticket(title='Login issue',priority='2')
print(t.priority)
Ticket(title='parth',priority='String temp')

# Example of the field validator 


class Ticket(BaseModel):
    title: str

    @field_validator("title")
    @classmethod
    def clean_title(cls,v:str) -> str:
        v = v.strip()
        if not v:
            raise ValueError("title cannot be empty")
        if len(v) < 10:
            raise ValueError("title is very small")
        return v

a = Ticket(title='  hi  ')
b = Ticket(title='  ')
c = Ticket(title='  hidjsghsoru ghorugh roughos evuh rhtw sr   ')


t = Ticket(title="parth")

class LLMClassification(BaseModel):
    label: str
    confidance: float = Field(ge=0,le=1)
    reasoning: str

    @model_validator(mode='after')
    def unknown_needs_low_confidance(self)-> Self:
        if self.label == 'unknown' and self.confidance > 0.5:
            raise ValueError(" 'unknown' must have low confidance")
        return self

modelclass = LLMClassification(lable='unknown',confidance='0.6',reasoning='best one')

def test_empty_title_reject():
    with pytest.raises(ValidationError) as exc_info:
        Ticket(title = "  ")
    assert exc_info.value.errors()[0]['loc'] == ("title",)