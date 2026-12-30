import pytest
from pydantic import ValidationError
from aiqa.models import Ticket,LLMClassification


@pytest.mark.parametrize(
    "field, bad_value",
    [("priority","urgent"),("category","spam"),("title","  ")],
    ids=["priority_not_allowed","category_not_allowed","title_only_spaces"],
)
def test_bad_ticket_rejected(ticket_factory, field, bad_value):
    with pytest.raises(ValidationError) as exc:
        ticket_factory(**{field:bad_value})
    assert exc.value.errors()[0]["loc"] == (field,)

@pytest.mark.parametrize(
    "field, good_value",
    [
        ("priority","low"),
        ("priority","medium"),
        ("priority","high"),
        ("category","bug"),
        ("category","feature"),
        ("category","question"),
    ],
    ids=["priority_low","priority_medium","prioirty_high","category_bug","category_feature","category_question"]
)
def test_good_ticket_pass(ticket_factory, field, good_value):
    ticket = ticket_factory(**{field:good_value})
    assert getattr(ticket, field) == good_value


def test_missing_title_rejected(ticket_factory):
    with pytest.raises(ValidationError) as exec:
        Ticket(id=1,body="temp",priority="low",category='bug')
    assert exec.value.errors()[0]["loc"] == ("title",)

def test_wrong_type_id_rejected(ticket_factory):
    with pytest.raises(ValidationError):
        ticket_factory(id="abc")

def test_ticket_round_trip(ticket):
    assert Ticket(**ticket.model_dump()) == ticket

def test_valid_LLMClasification():
    result = LLMClassification(label="bug",confidence=0.75,reasoning="found Login bug")
    assert result.label == "bug"
    assert result.confidence == 0.75
    assert result.reasoning == "found Login bug"

@pytest.mark.parametrize(
    "field, bad_value",
    [("confidence", 1.5), ("confidence", -0.1), ("label", "spam")],
    ids=["confidence_above_1", "confidence_below_0", "label_not_allowed"],
)
def test_invalid_llm_classification(field, bad_value):
    data = {"label": "bug", "confidence": 0.75, "reasoning": "found Login bug"}
    data[field] = bad_value
    with pytest.raises(ValidationError) as exc:
        LLMClassification(**data)
    assert exc.value.errors()[0]["loc"] == (field,)
