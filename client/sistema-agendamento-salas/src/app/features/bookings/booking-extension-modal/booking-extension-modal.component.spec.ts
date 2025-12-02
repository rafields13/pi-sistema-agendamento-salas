import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BookingExtensionModalComponent } from './booking-extension-modal.component';

describe('BookingExtensionModalComponent', () => {
  let component: BookingExtensionModalComponent;
  let fixture: ComponentFixture<BookingExtensionModalComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BookingExtensionModalComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BookingExtensionModalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
