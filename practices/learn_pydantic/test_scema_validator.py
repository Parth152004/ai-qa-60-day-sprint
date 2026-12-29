from datetime import datetime
from enum import Enum
from pydantic import BaseModel, Field
from typing import Literal
from datetime import datetime

class category(str,Enum):
    BUG = 'BUG'
    FEATURE ='FEATURE'

class Ticket(BaseModel):
    id : int
    priority: Literal['low','medium','high']
    category : category
    created_at : datetime = Field(default_factory=datetime.now)

t = Ticket(id=1,priority='high',category='BUG')

print(t.model_dump())
print(Ticket.model_json_schema())
