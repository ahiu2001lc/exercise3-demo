# Employee Management API (Spring Boot)

Find Employee With EntityGraph(only 1 query):
1.Hibernate:
select
    ee1_0.id,
    ee1_0.age,
    ee1_0.created_at,
    ee1_0.department_id,
    d1_0.id,
    d1_0.created_at,
    d1_0.name,
    ee1_0.email,
    ee1_0.name,
    s1_0.employee_id,
    s1_0.skill_id,
    s1_0.level,
    s2_0.id,
    s2_0.code,
    s2_0.name
from
    employee ee1_0
join
    department d1_0
on d1_0.id=ee1_0.department_id
left join
    employee_skill s1_0
on ee1_0.id=s1_0.employee_id
left join
    employee e1_0
on e1_0.id=s1_0.employee_id
left join
    skill s2_0
on s2_0.id=s1_0.skill_id
where
    ee1_0.id=?
order by
    s2_0.id

Find employee with findById(id) => N+1 khi trigger sang bảng department và skill
(Total 5 query):
1.Hibernate:
select
    ee1_0.id,
    ee1_0.age,
    ee1_0.created_at,
    ee1_0.department_id,
    ee1_0.email,
    ee1_0.name
from
    employee ee1_0
where
    ee1_0.id=?

2.Hibernate:
select
    s1_0.employee_id,
    s1_0.skill_id,
    s1_0.level
from
    employee_skill s1_0
left join
    employee e1_0
on e1_0.id=s1_0.employee_id
left join
    skill s2_0
on s2_0.id=s1_0.skill_id
where
    s1_0.employee_id=?
order by
    s2_0.id

3.Hibernate:
select
    se1_0.id,
    se1_0.code,
    se1_0.name
from
    skill se1_0
where
    se1_0.id=?

4.Hibernate:
select
    se1_0.id,
    se1_0.code,
    se1_0.name
from
    skill se1_0
where
    se1_0.id=?

5.Hibernate:
select
    de1_0.id,
    de1_0.created_at,
    de1_0.name
from
    department de1_0
where
    de1_0.id=?
