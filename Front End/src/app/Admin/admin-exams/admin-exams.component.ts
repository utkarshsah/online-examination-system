import { Component } from '@angular/core';
import { AdminServiceService } from '../../services/admin-service.service';
import { NgFor } from '@angular/common';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-admin-exams',
  imports: [NgFor,RouterLink],
  templateUrl: './admin-exams.component.html',
  styleUrl: './admin-exams.component.css'
})
export class AdminExamsComponent {
constructor(private service: AdminServiceService, private router: Router){}

  exams: any[] = [];
  
  userId: number = Number(localStorage.getItem('userid'));
  ngOnInit(){
    if (!this.userId) {
      this.router.navigate(['/login']);
      return;
    }
  
    this.service.listAdminExams(this.userId).subscribe((data)=>{
      this.exams = Array.isArray(data) ? data : [];
    });

  }

}
