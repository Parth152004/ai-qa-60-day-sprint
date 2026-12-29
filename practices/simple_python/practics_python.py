from abc import ABC,abstractmethod

class Candidate:
    def __init__(self,roll_no,name,marks,category,gender):
        self.roll_no = roll_no
        self.name = name
        self.marks = marks
        self.category = category
        self.gender = gender
    def print_candidate(self):
        print(f'Name : {self.name}\nRool No : {self.roll_no}\nMarks : {self.marks}\n _________________\n')

class GPRB(ABC):
    @abstractmethod
    def exam_syllabus(self):
        pass

class WPSI_TO(GPRB):
    def __init__(self):
        self.name = 'WPSI'
        self.exam_syll = ['Maths','Resoning','constitute','GK','Technical']
    def exam_syllabus(self):
        print(f'for {self.name} Following is sylabus')
        for subject in self.exam_syll:
            print(f'{subject}')

exam_list = [WPSI_TO()]
candidate_list = [Candidate(101,'suresh',152,'open','male'),Candidate(102,'kumar',101.5,'open','male')]

print(f'Following is exam list')
for exam in exam_list:
    print(f'{exam.name}')
    print('_-_-_-_-_-_-_-_-_-_-_\n')
    exam.exam_syllabus()

print(f'\nfollowing is candidate list')
for candidate in candidate_list:
    Candidate.print_candidate(candidate)
