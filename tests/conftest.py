import pytest

from aiqa.models import Ticket

@pytest.fixture
def ticket():
    return Ticket(
        id=1,
        title="Login fails",
        body="Clicking login shows no error",
        priority="high",
        category="bug",
    )

@pytest.fixture
def ticket_factory():
    def make(**changes):
        data = {
            "id": 1,
            "title": "Login button does nothing",
            "body": "Clicking login shows no error and no page change",
            "priority": "high",
            "category": "bug",
        }
        data.update(changes)
        return Ticket(**data)
    return make


@pytest.fixture
def valid_ticket(ticket_factory):
    return ticket_factory(title="Login Fails")