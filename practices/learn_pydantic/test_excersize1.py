import pytest
from pydantic import BaseModel, ValidationError, field_validator


class Ticket(BaseModel):
    title: str

    @field_validator("title")
    @classmethod
    def clean_title(cls, v: str) -> str:
        v = v.strip()
        if not v:
            raise ValueError("title must not be empty")
        if len(v) > 120:
            raise ValueError("title must be 120 characters or fewer")
        return v

def test_title_is_stripped():
    assert Ticket(title="  hi  ").title == "hi"


@pytest.mark.parametrize(
    "good_title",
    ["x" * 120],
    ids=["120_chars"],
)

def test_valid_title_accept(good_title):
    assert Ticket(title=good_title).title == good_title

@pytest.mark.parametrize(
    "bad_title",
    ["   ", "x" * 121],
    ids=["only_spaces", "bad_121_chars"],
)

def test_invalid_title_rejected(bad_title):
    with pytest.raises(ValidationError) as exc:
        Ticket(title=bad_title)
    assert exc.value.errors()[0]["loc"] == ("title",)