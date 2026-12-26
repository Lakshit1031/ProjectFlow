package com.hcl.resource_service.service.impl;

import com.hcl.resource_service.client.WorkspaceClient;
import com.hcl.resource_service.dto.ResourceDtos.*;
import com.hcl.resource_service.model.*;
import com.hcl.resource_service.repository.*;
import com.hcl.resource_service.service.ResourceService;
import java.math.*;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class ResourceServiceImpl implements ResourceService {
    private final WorkspaceClient workspace;
    private final BudgetRepository budgets;
    private final EstimateRepository estimates;
    private final ExpenseRepository expenses;
    public ResourceServiceImpl(WorkspaceClient workspace,BudgetRepository budgets,EstimateRepository estimates,ExpenseRepository expenses) {
        this.workspace=workspace;this.budgets=budgets;this.estimates=estimates;this.expenses=expenses;
    }
    private WorkspaceClient.Access owner(Long id,String token) {
        var a=workspace.access(id,token);
        if(!a.owner()) throw new ResponseStatusException(FORBIDDEN,"Only the assigned manager can make this change");
        return a;
    }
    private Budget locked(Long id) { return budgets.lock(id).orElseThrow(()->new ResponseStatusException(CONFLICT,"Allocate a project budget first")); }
    private BigDecimal total(Long id,Expense.Status status) {return expenses.total(id,status);}
    private BigDecimal cost(BigDecimal q,BigDecimal r) {return q.multiply(r).setScale(2,RoundingMode.HALF_UP);}
    private Summary snapshot(Long id,WorkspaceClient.Access a) {
        var b=budgets.findById(id);
        BigDecimal allocated=b.map(x->x.allocated).orElse(BigDecimal.ZERO);
        BigDecimal approved=total(id,Expense.Status.APPROVED);
        var lines=a.employee()?List.<EstimateLine>of():estimates.findByProjectIdOrderByIdDesc(id);
        var estimate=a.employee()?null:lines.stream().map(l->cost(l.quantity,l.unitRate)).reduce(BigDecimal.ZERO,BigDecimal::add);
        var rows=a.employee()?expenses.findByProjectIdAndEmployeeIdOrderByIdDesc(id,a.account().id()):expenses.findByProjectIdOrderByIdDesc(id);
        return new Summary(b.isPresent(),allocated,approved,allocated.subtract(approved),total(id,Expense.Status.PENDING),estimate,lines,rows);
    }
    @Override @Transactional(readOnly=true)
    public Summary summary(Long id,String token){return snapshot(id,workspace.access(id,token));}
    @Override @Transactional
    public Summary budget(Long id,BudgetInput input,String token){
        var a=owner(id,token);
        var existing=budgets.lock(id);
        if(input.amount().compareTo(total(id,Expense.Status.APPROVED))<0)
            throw new ResponseStatusException(CONFLICT,"Budget cannot be less than approved expenses");
        if(existing.isPresent()) {existing.get().allocated=input.amount();budgets.saveAndFlush(existing.get());}
        else budgets.saveAndFlush(new Budget(id,input.amount()));
        return snapshot(id,a);
    }
    @Override @Transactional
    public EstimateLine estimate(Long id,EstimateInput input,String token){
        owner(id,token);
        BigDecimal rate=input.unitRate();
        if(input.employeeId()!=null) {
            if(input.category()!=Category.LABOR) throw new ResponseStatusException(BAD_REQUEST,"Employee estimates must be labor");
            rate=workspace.candidates(token).stream().filter(c->input.employeeId().equals(c.id())).findFirst()
                .orElseThrow(()->new ResponseStatusException(BAD_REQUEST,"Choose an active employee with a profile")).hourlyRate();
        }
        if(rate==null || rate.signum()<0) throw new ResponseStatusException(BAD_REQUEST,"Enter a valid unit rate");
        return estimates.saveAndFlush(new EstimateLine(id,input.title().strip(),input.category().name(),input.employeeId(),input.quantity(),rate));
    }
    @Override @Transactional
    public void deleteEstimate(Long id,Long line,String token){
        owner(id,token);
        var item=estimates.findById(line).filter(x->id.equals(x.projectId))
            .orElseThrow(()->new ResponseStatusException(NOT_FOUND,"Estimate not found"));
        estimates.delete(item);
    }
    @Override @Transactional
    public Expense expense(Long id,ExpenseInput input,String token){
        var a=workspace.access(id,token);
        if(!a.employee()) throw new ResponseStatusException(FORBIDDEN,"Only assigned employees can request expenses");
        locked(id);
        if(input.amount().compareTo(budgets.findById(id).orElseThrow().allocated.subtract(total(id,Expense.Status.APPROVED)))>0)
            throw new ResponseStatusException(CONFLICT,"Expense exceeds available budget");
        return expenses.saveAndFlush(new Expense(id,a.account().id(),input.title().strip(),input.category().name(),input.amount(),input.justification().strip()));
    }
    @Override @Transactional
    public Expense review(Long id,Long expenseId,ReviewInput input,String token){
        var a=owner(id,token);
        var b=locked(id);
        var e=expenses.findById(expenseId).filter(x->id.equals(x.projectId))
            .orElseThrow(()->new ResponseStatusException(NOT_FOUND,"Expense not found"));
        if(e.status!=Expense.Status.PENDING) throw new ResponseStatusException(CONFLICT,"Expense already reviewed");
        if(input.status()==Expense.Status.PENDING) throw new ResponseStatusException(BAD_REQUEST,"Choose approve or reject");
        String note=input.note()==null?"":input.note().strip();
        if(input.status()==Expense.Status.REJECTED && note.isBlank()) throw new ResponseStatusException(BAD_REQUEST,"Rejection requires a reason");
        if(input.status()==Expense.Status.APPROVED && total(id,Expense.Status.APPROVED).add(e.amount).compareTo(b.allocated)>0)
            throw new ResponseStatusException(CONFLICT,"Insufficient remaining budget");
        e.status=input.status();e.reviewNote=note;e.reviewedAt=Instant.now();e.reviewedBy=a.account().id();
        return expenses.saveAndFlush(e);
    }
    @Override
    public List<Suggestion> suggestions(Long id,String skill,BigDecimal hours,String token){
        owner(id,token);
        if(hours==null || hours.signum()<=0 || hours.compareTo(new BigDecimal("10000"))>0)
            throw new ResponseStatusException(BAD_REQUEST,"Hours must be between 0 and 10000");
        String match=skill==null?"":skill.strip().toLowerCase(Locale.ROOT);
        return workspace.candidates(token).stream().map(c->{
            int level=c.skills().stream().filter(s->!match.isEmpty() && s.name().toLowerCase(Locale.ROOT).contains(match))
                .mapToInt(WorkspaceClient.Skill::level).max().orElse(0);
            return new Suggestion(c.id(),c.email(),c.hourlyRate(),c.weeklyCapacityHours(),c.skills(),level,
                cost(hours,c.hourlyRate()),hours.compareTo(c.weeklyCapacityHours())<=0);
        }).filter(s->match.isEmpty() || s.matchLevel()>0)
        .sorted(Comparator.comparing(Suggestion::matchLevel).reversed().thenComparing(Suggestion::withinWeeklyCapacity,Comparator.reverseOrder()).thenComparing(Suggestion::estimatedCost))
        .toList();
    }
}
